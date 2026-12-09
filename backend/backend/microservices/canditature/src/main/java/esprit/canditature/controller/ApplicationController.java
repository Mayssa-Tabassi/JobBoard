
package esprit.canditature.controller;

import esprit.canditature.dto.CandidatureRequest;
import esprit.canditature.dto.CandidatureResponse;
import esprit.canditature.service.ApplicationService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/mic3/candidature/applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    // GET : toutes les candidatures
    @GetMapping
    public List<CandidatureResponse> findAll(
            @RequestParam(required = false) Long candidateId,
            @RequestParam(required = false) Long jobId) {

        return applicationService.findAll(candidateId, jobId);
    }

    // GET : une candidature par ID
    @GetMapping("/{id}")
    public CandidatureResponse findById(@PathVariable Long id) {
        return applicationService.findById(id);
    }

    // POST : créer une candidature
    @PostMapping
    public ResponseEntity<CandidatureResponse> create(
            @RequestBody CandidatureRequest request) {

        CandidatureResponse response =
                applicationService.create(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }
    // PUT : modifier une candidature
    @PutMapping("/{id}")
    public CandidatureResponse update(
            @PathVariable Long id,
            @RequestBody CandidatureRequest request) {

        return applicationService.update(id, request);
    }

    // DELETE : supprimer une candidature
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {

        applicationService.delete(id);

        return ResponseEntity.noContent().build();
    }
}
