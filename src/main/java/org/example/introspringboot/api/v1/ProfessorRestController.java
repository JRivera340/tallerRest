package org.example.introspringboot.api.v1;

import org.example.introspringboot.api.v1.dto.ProfessorDTO;
import org.example.introspringboot.service.ProfessorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/professors")
public class ProfessorRestController {

    private final ProfessorService service;

    public ProfessorRestController(ProfessorService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> retrieveAllProfessors() {
        List<ProfessorDTO> allProfessors = service.findAll();
        Map<String, Object> result = createListResponse(allProfessors);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{professorId}")
    public ResponseEntity<Map<String, Object>> retrieveProfessorById(@PathVariable("professorId") Integer professorId) {
        ProfessorDTO professor = service.findById(professorId);

        if (professor == null) {
            return createNotFoundResponse();
        }

        Map<String, Object> result = new HashMap<>();
        result.put("data", professor);
        result.put("status", "success");
        return ResponseEntity.ok(result);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createProfessor(@RequestBody ProfessorDTO professorDTO) {
        ProfessorDTO createdProfessor = service.save(professorDTO);
        Map<String, Object> result = createSuccessResponse("Professor created successfully", createdProfessor);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @PutMapping("/{professorId}")
    public ResponseEntity<Map<String, Object>> updateProfessor(@PathVariable("professorId") Integer professorId,
            @RequestBody ProfessorDTO professorDTO) {
        professorDTO.setId(professorId);
        ProfessorDTO updatedProfessor = service.save(professorDTO);
        Map<String, Object> result = createUpdateResponse(updatedProfessor);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{professorId}")
    public ResponseEntity<Map<String, Object>> removeProfessor(@PathVariable("professorId") Integer professorId) {
        service.deleteById(professorId);
        Map<String, Object> result = createDeleteResponse(professorId);
        return ResponseEntity.ok(result);
    }

    private Map<String, Object> createListResponse(List<ProfessorDTO> professors) {
        Map<String, Object> result = new HashMap<>();
        result.put("count", professors.size());
        result.put("data", professors);
        result.put("status", "success");
        return result;
    }

    private ResponseEntity<Map<String, Object>> createNotFoundResponse() {
        Map<String, Object> result = new HashMap<>();
        result.put("error", "Professor not found");
        result.put("status", "fail");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(result);
    }

    private Map<String, Object> createSuccessResponse(String message, ProfessorDTO data) {
        Map<String, Object> result = new HashMap<>();
        result.put("message", message);
        result.put("data", data);
        result.put("status", "success");
        return result;
    }

    private Map<String, Object> createUpdateResponse(ProfessorDTO data) {
        Map<String, Object> result = new HashMap<>();
        result.put("message", "Professor updated successfully");
        result.put("data", data);
        return result;
    }

    private Map<String, Object> createDeleteResponse(Integer professorId) {
        Map<String, Object> result = new HashMap<>();
        result.put("message", "Professor removed successfully");
        result.put("deletedId", String.valueOf(professorId));
        result.put("status", "success");
        return result;
    }

}
