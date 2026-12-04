/**
 * Eventos del ciclo de vida de la changa (contratos del Sprint 8).
 *
 * Los publica el módulo de Felipe (ChangaServicio, ConfirmacionChangaServicio,
 * ChatServicio, ChatPostulacionServicio, ValoracionServicio) con
 * ApplicationEventPublisher. El módulo de Juan los escucha para
 * notificaciones, estado automático (RF37) y auditoría (RNF7), sin que un
 * módulo llame directo al otro.
 *
 * Se publican dentro de la transacción. Para reaccionar solo si el cambio se
 * guardó de verdad, escuchar con
 * {@code @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)}
 * en vez de {@code @EventListener}.
 */
package com.changaya.changaya_backend.eventos;
