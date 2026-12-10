import java.math.*;
import java.nio.file.*;
import java.io.*;
import java.time.*;
import java.util.*;
import java.util.stream.*;

class SorveteService {
  final ProdutoCsvRepository produtos; final VendaCsvRepository vendas;
  SorveteService(Path pasta){produtos=new ProdutoCsvRepository(pasta.resolve("produtos.csv"));vendas=new VendaCsvRepository(pasta.resolve("vendas.csv"));}
  Produto cadastrarProduto(String nome,TipoProduto tipo,BigDecimal preco,int qtd){Produto p=new Produto(UUID.randomUUID(),nome,tipo,preco,qtd);List<Produto> all=produtos.listar();all.add(p);produtos.salvarTodos(all);return p;}
  List<Produto> consultarEstoque(){return produtos.listar();}
  List<Venda> listarVendas(){return vendas.listar();}
  Venda registrarVenda(UUID id,int qtd,FormaPagamento forma,BigDecimal pago){
    List<Produto> all=produtos.listar();Produto p=all.stream().filter(x->x.id.equals(id)).findFirst().orElseThrow(()->new IllegalArgumentException("Produto nao encontrado"));
    if(qtd<=0||qtd>p.quantidadeAtual)throw new IllegalArgumentException("Estoque insuficiente ou quantidade invalida");
    Venda v=new Venda(UUID.randomUUID(),LocalDateTime.now(),p,qtd,forma,pago);
    List<Venda> historico=vendas.listar();historico.add(v);
    // CSV em dois arquivos nao oferece transacao atomica: se a segunda gravacao falhar, restauramos o primeiro.
    List<Produto> original=produtos.listar();p.baixar(qtd);
    produtos.salvarTodos(all);
    try{vendas.salvarTodos(historico);}catch(RuntimeException e){try{produtos.salvarTodos(original);}catch(RuntimeException rollback){e.addSuppressed(rollback);}throw e;}
    return v;
  }
  Produto reporEstoque(UUID id,int qtd){List<Produto> all=produtos.listar();Produto p=all.stream().filter(x->x.id.equals(id)).findFirst().orElseThrow(()->new IllegalArgumentException("Produto nao encontrado"));p.repor(qtd);produtos.salvarTodos(all);return p;}
}
