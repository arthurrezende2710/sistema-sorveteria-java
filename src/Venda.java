import java.math.*;
import java.nio.file.*;
import java.io.*;
import java.time.*;
import java.util.*;
import java.util.stream.*;

class Venda {
  final UUID id,produtoId; final LocalDateTime dataHora; final String nomeProduto; final int quantidade;
  final BigDecimal precoUnitarioAplicado,valorPago,troco; final FormaPagamento formaPagamento;
  Venda(UUID id,LocalDateTime dataHora,Produto p,int qtd,FormaPagamento forma,BigDecimal pago){
    if(qtd<=0||forma==null)throw new IllegalArgumentException("Venda invalida");
    this.id=id;this.dataHora=dataHora;this.produtoId=p.id;this.nomeProduto=p.nomeSabor;this.quantidade=qtd;this.precoUnitarioAplicado=p.precoUnitario;this.formaPagamento=forma;
    BigDecimal total=total();
    if(forma==FormaPagamento.DINHEIRO){if(pago==null||pago.compareTo(total)<0)throw new IllegalArgumentException("Valor recebido insuficiente");this.valorPago=pago;this.troco=pago.subtract(total);}
    else {this.valorPago=null;this.troco=BigDecimal.ZERO.setScale(2);}
  }
  Venda(UUID id,LocalDateTime dataHora,UUID produtoId,String nome,int qtd,BigDecimal preco,FormaPagamento forma,BigDecimal pago,BigDecimal troco){
    this.id=id;this.dataHora=dataHora;this.produtoId=produtoId;this.nomeProduto=nome;this.quantidade=qtd;this.precoUnitarioAplicado=preco;this.formaPagamento=forma;this.valorPago=pago;this.troco=troco;
  }
  BigDecimal total(){return precoUnitarioAplicado.multiply(BigDecimal.valueOf(quantidade));}
}
