package esprit.canditature;

import esprit.canditature.dto.Candidate;
import esprit.canditature.feignClient.CandidatClient;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/mic3/candidature")
public class CandidatureController {

    private final CandidatClient candidatClient;

    public CandidatureController(CandidatClient candidatClient) {
        this.candidatClient = candidatClient;
    }

    @GetMapping("/candidat/{id}")
    public Candidate getCandidat(@PathVariable("id") long id) {
        return candidatClient.findById(id);
    }
}
