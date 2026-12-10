import java.math.*;
import java.nio.file.*;
import java.io.*;
import java.time.*;
import java.util.*;
import java.util.stream.*;

class RelatorioService {
  RelatorioFechamento gerar(LocalDate data,List<Venda> vendas){BigDecimal dinheiro=BigDecimal.ZERO,pix=BigDecimal.ZERO;int itens=0;Map<String,Integer> ranking=new HashMap<>();for(Venda v:vendas){if(!v.dataHora.toLocalDate().equals(data))continue;itens+=v.quantidade;ranking.merge(v.nomeProduto,v.quantidade,Integer::sum);if(v.formaPagamento==FormaPagamento.DINHEIRO)dinheiro=dinheiro.add(v.total());else pix=pix.add(v.total());}List<ItemRankingVenda> r=ranking.entrySet().stream().sorted((a,b)->{int c=Integer.compare(b.getValue(),a.getValue());return c!=0?c:a.getKey().compareTo(b.getKey());}).map(e->new ItemRankingVenda(e.getKey(),e.getValue())).collect(Collectors.toList());return new RelatorioFechamento(data,dinheiro,pix,itens,r);}
}
