import java.math.*;
import java.nio.file.*;
import java.io.*;
import java.time.*;
import java.util.*;
import java.util.stream.*;

class RelatorioFechamento {
  final LocalDate data;final BigDecimal totalDinheiro,totalPix,faturamentoTotal;final int totalItensVendidos;final List<ItemRankingVenda> ranking;
  RelatorioFechamento(LocalDate data,BigDecimal dinheiro,BigDecimal pix,int itens,List<ItemRankingVenda> ranking){this.data=data;totalDinheiro=dinheiro;totalPix=pix;faturamentoTotal=dinheiro.add(pix);totalItensVendidos=itens;this.ranking=ranking;}
  public String toString(){return "Fechamento "+data+" | Dinheiro R$"+totalDinheiro+" | Pix R$"+totalPix+" | Total R$"+faturamentoTotal+" | Itens "+totalItensVendidos+" | Ranking "+ranking;}
}
