package br.com.infnet.missioncontrol.service;

import br.com.infnet.missioncontrol.model.AvaliacaoMissaoResponse;
import br.com.infnet.missioncontrol.model.Missao;
import br.com.infnet.missioncontrol.model.StatusMissao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AvaliacaoMissaoServiceTest {

    @InjectMocks
    private AvaliacaoMissaoService service;

    @Mock
    private MissaoService missaoService;

    @Test
    @DisplayName("Deve aprovar missão válida")
    public void deveAprovarMissaoValida() {
        Missao missao = criarMissao(1L, StatusMissao.PLANEJADA, Year.now().getValue() + 1, List.of("Lia", "Mateus"));
        when(missaoService.buscarPeloId(1L)).thenReturn(missao);

        AvaliacaoMissaoResponse resultado = service.avaliar(1L);

        assertEquals(1L, resultado.missaoId());
        assertTrue(resultado.prontaParaLancamento());
        assertEquals("Missão pronta para lançamento", resultado.mensagem());
        verify(missaoService, times(1)).buscarPeloId(1L);
    }

    @Test
    @DisplayName("Deve aprovar missão prevista para o ano atual")
    public void deveAprovarMissaoNoAnoAtual() {
        Missao missao = criarMissao(1L, StatusMissao.PLANEJADA, Year.now().getValue(), List.of("Lia"));
        when(missaoService.buscarPeloId(1L)).thenReturn(missao);

        AvaliacaoMissaoResponse resultado = service.avaliar(1L);

        assertEquals(1L, resultado.missaoId());
        assertTrue(resultado.prontaParaLancamento());
        assertEquals("Missão pronta para lançamento", resultado.mensagem());
        verify(missaoService, times(1)).buscarPeloId(1L);
    }

    @Test
    @DisplayName("Não deve aprovar missão fora do status PLANEJADA")
    public void naoDeveAprovarStatusInvalido() {
        Missao missao = criarMissao(2L, StatusMissao.EM_ANDAMENTO, Year.now().getValue() + 1, List.of("Nina"));
        when(missaoService.buscarPeloId(2L)).thenReturn(missao);

        AvaliacaoMissaoResponse resultado = service.avaliar(2L);

        assertEquals(2L, resultado.missaoId());
        assertFalse(resultado.prontaParaLancamento());
        assertEquals("A missão precisa estar planejada", resultado.mensagem());
        verify(missaoService, times(1)).buscarPeloId(2L);
    }

    @Test
    @DisplayName("Não deve aprovar missão sem tripulantes")
    public void naoDeveAprovarSemTripulantes() {
        Missao missao = criarMissao(3L, StatusMissao.PLANEJADA, Year.now().getValue() + 1, List.of());
        when(missaoService.buscarPeloId(3L)).thenReturn(missao);

        AvaliacaoMissaoResponse resultado = service.avaliar(3L);

        assertEquals(3L, resultado.missaoId());
        assertFalse(resultado.prontaParaLancamento());
        assertEquals("A missão precisa ter ao menos um tripulante", resultado.mensagem());
        verify(missaoService, times(1)).buscarPeloId(3L);
    }

    @Test
    @DisplayName("Não deve aprovar missão com ano no passado")
    public void naoDeveAprovarAnoNoPassado() {
        Missao missao = criarMissao(4L, StatusMissao.PLANEJADA, Year.now().getValue() - 1, List.of("Ana"));
        when(missaoService.buscarPeloId(4L)).thenReturn(missao);

        AvaliacaoMissaoResponse resultado = service.avaliar(4L);

        assertEquals(4L, resultado.missaoId());
        assertFalse(resultado.prontaParaLancamento());
        assertEquals("O ano de lançamento não pode estar no passado", resultado.mensagem());
        verify(missaoService, times(1)).buscarPeloId(4L);
    }

    @Test
    @DisplayName("Deve lançar exceção quando a missão não existe")
    public void deveLancarExcecaoMissaoInexistente() {
        when(missaoService.buscarPeloId(99L)).thenReturn(null);

        NoSuchElementException exp = assertThrows(NoSuchElementException.class,
                () -> service.avaliar(99L));

        assertEquals("Missão não encontrada", exp.getMessage());
        verify(missaoService, times(1)).buscarPeloId(99L);
    }

    @Test
    @DisplayName("Deve rejeitar ID nulo, zero ou negativo")
    public void deveRejeitarIdInvalido() {
        IllegalArgumentException expNulo = assertThrows(IllegalArgumentException.class,
                () -> service.avaliar(null));
        assertEquals("O ID da missão deve ser positivo", expNulo.getMessage());

        IllegalArgumentException expZero = assertThrows(IllegalArgumentException.class,
                () -> service.avaliar(0L));
        assertEquals("O ID da missão deve ser positivo", expZero.getMessage());

        IllegalArgumentException expNegativo = assertThrows(IllegalArgumentException.class,
                () -> service.avaliar(-1L));
        assertEquals("O ID da missão deve ser positivo", expNegativo.getMessage());

        verify(missaoService, never()).buscarPeloId(any());
    }

    private Missao criarMissao(Long id, StatusMissao status, Integer ano, List<String> tripulantes) {
        return new Missao(id, "Aurora Lunar", "Lua", ano, status, new ArrayList<>(tripulantes), "teste@teste.com");
    }
}