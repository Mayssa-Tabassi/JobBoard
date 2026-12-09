
package esprit.canditature.dto;

/** JSON reçu de CANDIDAT. */
public record Address(
        Long id,
        String street,
        String houseNumber,
        String zipCode,
        Long candidateId
) {
}
