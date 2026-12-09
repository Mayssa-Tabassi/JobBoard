
package esprit.canditature.service;

import esprit.canditature.feignClient.CandidatClient;
import esprit.canditature.feignClient.JobClient;
import esprit.canditature.dto.Candidate;
import esprit.canditature.dto.JobResponse;
import esprit.canditature.dto.CandidatureRequest;
import esprit.canditature.dto.CandidatureResponse;
import esprit.canditature.entity.Application;
import esprit.canditature.repository.ApplicationRepository;

import feign.FeignException;
import feign.RetryableException;
import feign.codec.DecodeException;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class ApplicationService {

    private final ApplicationRepository repository;
    private final CandidatClient candidatClient;
    private final JobClient jobClient;

    public ApplicationService(
            ApplicationRepository repository,
            CandidatClient candidatClient,
            JobClient jobClient) {
        this.repository = repository;
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
    }

    // Vérifier et récupérer un candidat
    private Candidate getCandidate(Long id) {
        try {
            return candidatClient.findById(id);

        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Candidat introuvable : " + id
            );

        } catch (RetryableException e) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Microservice candidat indisponible"
            );

        } catch (DecodeException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Réponse JSON invalide du candidat"
            );

        } catch (FeignException e) {
            throw new ResponseStatusException(
                    e.status() == 503
                            ? HttpStatus.SERVICE_UNAVAILABLE
                            : HttpStatus.BAD_GATEWAY,
                    "Erreur du microservice candidat"
            );
        }
    }

    // Vérifier et récupérer un job
    private JobResponse getJob(Long id) {
        try {
            return jobClient.findById(id);

        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Job introuvable : " + id
            );

        } catch (RetryableException e) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Microservice job indisponible"
            );

        } catch (DecodeException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Réponse JSON invalide du job"
            );

        } catch (FeignException e) {
            throw new ResponseStatusException(
                    e.status() == 503
                            ? HttpStatus.SERVICE_UNAVAILABLE
                            : HttpStatus.BAD_GATEWAY,
                    "Erreur du microservice job"
            );
        }
    }

    // Vérifier la date
    private void validateDate(LocalDate date) {
        if (date != null && date.isAfter(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La date ne peut pas être dans le futur"
            );
        }
    }

    // Construire la réponse enrichie
    private CandidatureResponse toResponse(Application app) {

        Candidate candidate = getCandidate(app.getCandidateId());
        JobResponse job = getJob(app.getJobId());

        return new CandidatureResponse(
                app.getId(),
                app.getMotivation(),
                app.getApplicationDate(),
                candidate,
                job
        );
    }

    // 1. Liste des candidatures avec filtres
    @Transactional(readOnly = true)
    public List<CandidatureResponse> findAll(
            Long candidateId, Long jobId) {

        return repository.searchApplications(candidateId, jobId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // 2. Récupérer une candidature par ID
    @Transactional(readOnly = true)
    public CandidatureResponse findById(Long id) {

        Application app = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Candidature introuvable"
                ));

        return toResponse(app);
    }

    // 3. Créer une candidature
    @Transactional
    public CandidatureResponse create(CandidatureRequest request) {

        // Vérifier les champs obligatoires
        if (request.candidateId() == null
                || request.jobId() == null
                || request.motivation() == null
                || request.motivation().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "candidateId, jobId et motivation sont obligatoires"
            );
        }

        // REGLE 1 : candidat doit exister
        Candidate candidate = getCandidate(request.candidateId());

        // REGLE 2 : job doit exister
        JobResponse job = getJob(request.jobId());

        // REGLE 3 : job doit être disponible
        if (!Boolean.TRUE.equals(job.available())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Le job n'est pas disponible"
            );
        }

        // REGLE 4 : pas de candidature en double
        if (repository.existsByCandidateIdAndJobId(
                request.candidateId(), request.jobId())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ce candidat a déjà postulé à ce job"
            );
        }

        // REGLE 5 : date ne doit pas être future
        LocalDate date = request.applicationDate() == null
                ? LocalDate.now()
                : request.applicationDate();

        validateDate(date);

        // Enregistrement
        Application app = new Application(
                candidate.id(),
                job.id(),
                request.motivation(),
                date
        );

        Application saved = repository.save(app);

        return new CandidatureResponse(
                saved.getId(),
                saved.getMotivation(),
                saved.getApplicationDate(),
                candidate,
                job
        );
    }

    // 4. Modifier une candidature
    @Transactional
    public CandidatureResponse update(
            Long id, CandidatureRequest request) {

        Application app = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Candidature introuvable"
                ));

        if (request.motivation() != null) {
            if (request.motivation().isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Motivation invalide"
                );
            }
            app.setMotivation(request.motivation());
        }

        if (request.applicationDate() != null) {
            validateDate(request.applicationDate());
            app.setApplicationDate(request.applicationDate());
        }

        repository.save(app);

        return toResponse(app);
    }

    // 5. Supprimer une candidature
    @Transactional
    public void delete(Long id) {

        Application app = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Candidature introuvable"
                ));

        repository.delete(app);
    }
}
