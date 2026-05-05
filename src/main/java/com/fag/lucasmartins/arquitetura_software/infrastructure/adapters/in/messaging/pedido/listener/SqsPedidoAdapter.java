package com.fag.lucasmartins.arquitetura_software.infrastructure.adapters.in.messaging.pedido.listener;

import com.fag.lucasmartins.arquitetura_software.application.ports.in.service.PedidoServicePort;
import com.fag.lucasmartins.arquitetura_software.core.domain.bo.PedidoBO;
import com.fag.lucasmartins.arquitetura_software.infrastructure.adapters.in.messaging.exceptions.ConsumerSQSException;
import com.fag.lucasmartins.arquitetura_software.infrastructure.adapters.in.messaging.pedido.dto.PedidoEventDTO;
import com.fag.lucasmartins.arquitetura_software.infrastructure.adapters.in.messaging.pedido.mapper.PedidoMapper;
import io.awspring.cloud.sqs.annotation.SqsListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class SqsPedidoAdapter {

    private static final Logger log = LoggerFactory.getLogger(SqsPedidoAdapter.class);

    private final PedidoServicePort service;
    private final PedidoMapper mapper;

    public SqsPedidoAdapter(PedidoServicePort service,
                            PedidoMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @SqsListener("${queue.order-events}")
    public void receber(PedidoEventDTO dto) {

        try {
            log.info("Pedido recebido para cliente {}", dto.getCustomerId());

            PedidoBO pedido = mapper.toPedido(dto);

            service.criarPedido(pedido);

            log.info("Pedido processado com sucesso para cliente {}", dto.getCustomerId());

        } catch (Exception e) {
            log.error("Erro ao processar pedido {}", dto.getCustomerId(), e);

            throw new ConsumerSQSException(
                    "Erro ao processar pedido " + dto.getCustomerId(), e
            );
        }
    }
}