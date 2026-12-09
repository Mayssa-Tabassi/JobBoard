
package esprit.canditature.dto;

import java.time.LocalDate;

/** JSON reçu de JOB. */
public record JobResponse(
        Long id,
        String name,
        String description,
        Boolean available,
        LocalDate date,
        CategoryResponse category
) {
}
