
package esprit.canditature.repository;

import esprit.canditature.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ApplicationRepository
        extends JpaRepository<Application, Long> {

    // Vérifier si le candidat a déjà postulé au job
    boolean existsByCandidateIdAndJobId(
            Long candidateId,
            Long jobId
    );

    // Rechercher les candidatures selon les filtres
    @Query("""
        SELECT a FROM Application a
        WHERE (:candidateId IS NULL OR a.candidateId = :candidateId)
        AND (:jobId IS NULL OR a.jobId = :jobId)
        """)
    List<Application> searchApplications(
            @Param("candidateId") Long candidateId,
            @Param("jobId") Long jobId
    );
}
