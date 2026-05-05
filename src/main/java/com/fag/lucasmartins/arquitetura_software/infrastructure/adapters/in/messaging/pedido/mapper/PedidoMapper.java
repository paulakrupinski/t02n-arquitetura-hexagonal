package com.fag.lucasmartins.arquitetura_software.infrastructure.adapters.in.messaging.pedido.mapper;

import com.fag.lucasmartins.arquitetura_software.core.domain.bo.*;
import com.fag.lucasmartins.arquitetura_software.infrastructure.adapters.in.messaging.pedido.dto.PedidoEventDTO;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class PedidoMapper {

    public PedidoBO toPedido(PedidoEventDTO dto) {

        PedidoBO pedido = new PedidoBO();
        pedido.setCep(dto.getZipCode());

        PessoaBO pessoa = new PessoaBO();
        pessoa.setId(dto.getCustomerId());
        pedido.setPessoa(pessoa);

        List<PedidoProdutoBO> itens =
                dto.getOrderItems() == null
                        ? List.of()
                        : dto.getOrderItems()
                        .stream()
                        .map(this::toItem)
                        .collect(Collectors.toList());

        pedido.setItens(itens);

        return pedido;
    }

    private PedidoProdutoBO toItem(PedidoEventDTO.PedidoItemDTO item) {

        PedidoProdutoBO pedidoItem = new PedidoProdutoBO();

        ProdutoBO produto = new ProdutoBO();
        produto.setId(item.getSku());

        pedidoItem.setProduto(produto);
        pedidoItem.setQuantidade(item.getAmount());

        return pedidoItem;
    }
}