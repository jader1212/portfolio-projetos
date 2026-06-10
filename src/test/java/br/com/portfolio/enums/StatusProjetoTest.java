package br.com.portfolio.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StatusProjetoTest {

    @Test
    void deveInformarProximoStatus() {
        assertEquals(StatusProjeto.ANALISE_REALIZADA, StatusProjeto.EM_ANALISE.proximo());
        assertEquals(StatusProjeto.ANALISE_APROVADA, StatusProjeto.ANALISE_REALIZADA.proximo());
        assertEquals(StatusProjeto.INICIADO, StatusProjeto.ANALISE_APROVADA.proximo());
    }

    @Test
    void statusFinalizadoNaoTemProximo() {
        assertNull(StatusProjeto.ENCERRADO.proximo());
        assertNull(StatusProjeto.CANCELADO.proximo());
    }

    @Test
    void deveBloquearExclusaoConformeRegra() {
        assertTrue(StatusProjeto.INICIADO.impedeExclusao());
        assertTrue(StatusProjeto.EM_ANDAMENTO.impedeExclusao());
        assertTrue(StatusProjeto.ENCERRADO.impedeExclusao());
    }
}
