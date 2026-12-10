import java.math.*;
import java.nio.file.*;
import java.io.*;
import java.time.*;
import java.util.*;
import java.util.stream.*;

class Produto {
  final UUID id; final String nomeSabor; final TipoProduto tipo; final BigDecimal precoUnitario; int quantidadeAtual;
  Produto(UUID id,String nome,TipoProduto tipo,BigDecimal preco,int quantidade){
    if(id==null||nome==null||nome.isBlank()||nome.contains("\n")||nome.contains("\r")||tipo==null||preco==null||preco.setScale(2,RoundingMode.HALF_UP).signum()<=0||quantidade<0)throw new IllegalArgumentException("Produto invalido");
    this.id=id;this.nomeSabor=nome;this.tipo=tipo;this.precoUnitario=preco.setScale(2,RoundingMode.HALF_UP);this.quantidadeAtual=quantidade;
  }
  boolean estoqueBaixo(){return quantidadeAtual<=5;}
  void baixar(int qtd){if(qtd<=0||qtd>quantidadeAtual)throw new IllegalArgumentException("Quantidade invalida ou estoque insuficiente");quantidadeAtual-=qtd;}
  void repor(int qtd){if(qtd<=0||qtd>Integer.MAX_VALUE-quantidadeAtual)throw new IllegalArgumentException("Reposicao invalida");quantidadeAtual+=qtd;}
}
