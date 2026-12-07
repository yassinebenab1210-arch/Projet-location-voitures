package tn.fst.location_voitures.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.fst.location_voitures.controller.CategorieController;
import tn.fst.location_voitures.service.CategorieService;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// ne démarre pas Spring Boot : aucune base MySQL nécessaire
class GlobalExceptionHandlerTest {

    private final CategorieService service = mock(CategorieService.class);
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new CategorieController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void ressourceIntrouvable404() throws Exception {
        when(service.findById(1L)).thenThrow(new ResourceNotFoundException("introuvable"));
        mvc.perform(get("/api/categories/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("introuvable"));
    }

    @Test
    void regleDeGestion409() throws Exception {
        when(service.findById(1L)).thenThrow(new BusinessException("refusé"));
        mvc.perform(get("/api/categories/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("refusé"));
    }

    @Test
    void contrainteBase409() throws Exception {
        when(service.findById(1L)).thenThrow(new DataIntegrityViolationException("duplicate"));
        mvc.perform(get("/api/categories/1"))
                .andExpect(status().isConflict());
    }

    @Test
    void champsInvalides400() throws Exception {
        mvc.perform(post("/api/categories").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("libelle")));
    }

    @Test
    void jsonMalForme400() throws Exception {
        mvc.perform(post("/api/categories").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void identifiantNonNumerique400() throws Exception {
        mvc.perform(get("/api/categories/abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void methodeNonAutorisee405() throws Exception {
        mvc.perform(patch("/api/categories/1"))
                .andExpect(status().isMethodNotAllowed());
    }

    @Test
    void erreurImprevue500SansDetailInterne() throws Exception {
        when(service.findById(1L)).thenThrow(new IllegalStateException("secret interne"));
        mvc.perform(get("/api/categories/1"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("Une erreur est survenue"));
    }
}
