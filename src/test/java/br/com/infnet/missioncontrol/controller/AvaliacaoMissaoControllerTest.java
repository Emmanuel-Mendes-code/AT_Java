package br.com.infnet.missioncontrol.controller;

import br.com.infnet.missioncontrol.model.AvaliacaoMissaoResponse;
import br.com.infnet.missioncontrol.service.AvaliacaoMissaoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.NoSuchElementException;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AvaliacaoMissaoController.class)
public class AvaliacaoMissaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AvaliacaoMissaoService service;

    @Test
    @DisplayName("Deve retornar 200 OK quando a missão está pronta para lançamento")
    void deveRetornarOkParaMissaoPronta() throws Exception {
        AvaliacaoMissaoResponse resposta = new AvaliacaoMissaoResponse(1L, true, "Missão pronta para lançamento");
        when(service.avaliar(1L)).thenReturn(resposta);

        mockMvc.perform(get("/avaliacoes/missoes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.missaoId").value(1))
                .andExpect(jsonPath("$.prontaParaLancamento").value(true))
                .andExpect(jsonPath("$.mensagem").value("Missão pronta para lançamento"));

        verify(service, times(1)).avaliar(1L);
    }

    @Test
    @DisplayName("Deve retornar 200 OK mesmo quando a missão não está pronta")
    void deveRetornarOkParaMissaoNaoPronta() throws Exception {
        AvaliacaoMissaoResponse resposta = new AvaliacaoMissaoResponse(2L, false, "A missão precisa estar planejada");
        when(service.avaliar(2L)).thenReturn(resposta);

        mockMvc.perform(get("/avaliacoes/missoes/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.missaoId").value(2))
                .andExpect(jsonPath("$.prontaParaLancamento").value(false))
                .andExpect(jsonPath("$.mensagem").value("A missão precisa estar planejada"));

        verify(service, times(1)).avaliar(2L);
    }

    @Test
    @DisplayName("Deve retornar 400 Bad Request para ID inválido")
    void deveRetornarBadRequestParaIdInvalido() throws Exception {
        when(service.avaliar(0L)).thenThrow(new IllegalArgumentException("O ID da missão deve ser positivo"));

        mockMvc.perform(get("/avaliacoes/missoes/0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("O ID da missão deve ser positivo"));

        verify(service, times(1)).avaliar(0L);
    }

    @Test
    @DisplayName("Deve retornar 404 Not Found quando a missão não existe")
    void deveRetornarNotFoundParaMissaoInexistente() throws Exception {
        when(service.avaliar(99L)).thenThrow(new NoSuchElementException("Missão não encontrada"));

        mockMvc.perform(get("/avaliacoes/missoes/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Missão não encontrada"));

        verify(service, times(1)).avaliar(99L);
    }
}