import com.sun.net.httpserver.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.math.*;
import java.time.*;
import java.util.*;
import java.util.stream.*;
import java.io.*;

public class ApiServer {
    private final SorveteService service;
    private final RelatorioService reports = new RelatorioService();
    ApiServer(Path data) throws IOException { Files.createDirectories(data); service = new SorveteService(data); }
    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        ApiServer api = new ApiServer(Path.of(args.length > 1 ? args[1] : "data"));
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/", api::handle);
        server.start();
        System.out.println("API: http://127.0.0.1:" + port);
    }
    // Serializa operações para evitar vendas concorrentes sobre o mesmo saldo.
    private synchronized void handle(HttpExchange x) throws IOException {
        int status = 200; String body;
        try {
            String path = x.getRequestURI().getPath(), method = x.getRequestMethod();
            Map<String,String> p = params(x.getRequestURI().getRawQuery());
            if (method.equals("POST") || method.equals("PATCH")) {
                byte[] bytes = x.getRequestBody().readNBytes(16385);
                if (bytes.length > 16384) throw new IllegalArgumentException("Corpo muito grande");
                p.putAll(params(new String(bytes, StandardCharsets.UTF_8)));
            }
            if (path.equals("/produtos") && method.equals("GET")) {
                body = array(service.consultarEstoque().stream().map(ApiServer::produto).toList());
            } else if (path.equals("/produtos") && method.equals("POST")) {
                body = produto(service.cadastrarProduto(req(p,"nome"), TipoProduto.valueOf(req(p,"tipo")), money(p,"preco"), integer(p,"quantidade"))); status=201;
            } else if (path.matches("/produtos/[^/]+/estoque") && method.equals("PATCH")) {
                UUID id=UUID.fromString(path.split("/")[2]); find(id); body=produto(service.reporEstoque(id,integer(p,"quantidade")));
            } else if (path.matches("/produtos/[^/]+") && method.equals("GET")) {
                body=produto(find(UUID.fromString(path.split("/")[2])));
            } else if (path.equals("/vendas") && method.equals("POST")) {
                UUID id=UUID.fromString(req(p,"produtoId")); find(id);
                FormaPagamento forma=FormaPagamento.valueOf(req(p,"forma"));
                body=venda(service.registrarVenda(id,integer(p,"quantidade"),forma,forma==FormaPagamento.DINHEIRO?money(p,"valorPago"):null)); status=201;
            } else if (path.equals("/vendas") && method.equals("GET")) {
                body=array(service.listarVendas().stream().map(ApiServer::venda).toList());
            } else if (path.equals("/relatorios/fechamento") && method.equals("GET")) {
                body=relatorio(reports.gerar(LocalDate.parse(req(p,"data")),service.listarVendas()));
            } else { status=404; body=error("Rota inexistente"); }
        } catch (NoSuchElementException e) { status=404; body=error(e.getMessage()); }
          catch (IllegalArgumentException | java.time.DateTimeException | ArithmeticException e) { status=400; body=error(e.getMessage()); }
          catch (RuntimeException e) { status=500; body=error("Falha interna de persistencia ou processamento"); e.printStackTrace(); }
        byte[] bytes=body.getBytes(StandardCharsets.UTF_8);
        x.getResponseHeaders().set("Content-Type","application/json; charset=utf-8");
        x.sendResponseHeaders(status,bytes.length); try(var out=x.getResponseBody()){out.write(bytes);} finally{x.close();}
    }
    private Produto find(UUID id){return service.consultarEstoque().stream().filter(p->p.id.equals(id)).findFirst().orElseThrow(()->new NoSuchElementException("Produto nao encontrado"));}
    static Map<String,String> params(String raw){Map<String,String> m=new HashMap<>();if(raw!=null&&!raw.isEmpty())for(String part:raw.split("&")){String[] a=part.split("=",2);m.put(URLDecoder.decode(a[0],StandardCharsets.UTF_8),URLDecoder.decode(a.length==2?a[1]:"",StandardCharsets.UTF_8));}return m;}
    static String req(Map<String,String> p,String k){String v=p.get(k);if(v==null||v.isBlank())throw new IllegalArgumentException("Campo obrigatorio: "+k);return v;}
    static int integer(Map<String,String> p,String k){return Integer.parseInt(req(p,k));}
    static BigDecimal money(Map<String,String> p,String k){return new BigDecimal(req(p,k)).setScale(2,RoundingMode.UNNECESSARY);}
    static String q(Object o){if(o==null)return "null";StringBuilder b=new StringBuilder("\"");for(char c:o.toString().toCharArray()){switch(c){case '"'->b.append("\\\"");case '\\'->b.append("\\\\");default->{if(c<32)b.append(String.format("\\u%04x",(int)c));else b.append(c);}}}return b.append('"').toString();}
    static String array(List<String> a){return "["+String.join(",",a)+"]";}
    static String error(String s){return "{\"erro\":"+q(s)+"}";}
    static String produto(Produto p){return "{\"id\":"+q(p.id)+",\"nome\":"+q(p.nomeSabor)+",\"tipo\":"+q(p.tipo)+",\"preco\":"+p.precoUnitario+",\"quantidade\":"+p.quantidadeAtual+",\"estoqueBaixo\":"+p.estoqueBaixo()+"}";}
    static String venda(Venda v){return "{\"id\":"+q(v.id)+",\"dataHora\":"+q(v.dataHora)+",\"produtoId\":"+q(v.produtoId)+",\"nome\":"+q(v.nomeProduto)+",\"quantidade\":"+v.quantidade+",\"forma\":"+q(v.formaPagamento)+",\"total\":"+v.total()+",\"valorPago\":"+v.valorPago+",\"troco\":"+v.troco+"}";}
    static String relatorio(RelatorioFechamento r){return "{\"data\":"+q(r.data)+",\"totalDinheiro\":"+r.totalDinheiro+",\"totalPix\":"+r.totalPix+",\"faturamentoTotal\":"+r.faturamentoTotal+",\"totalItensVendidos\":"+r.totalItensVendidos+",\"ranking\":"+array(r.ranking.stream().map(i->"{\"nome\":"+q(i.nomeProduto)+",\"quantidade\":"+i.quantidadeVendida+"}").toList())+"}";}
}
