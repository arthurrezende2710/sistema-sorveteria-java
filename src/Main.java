import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;

public class Main {
    private static final Scanner in=new Scanner(System.in);
    private static final HttpClient http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private static String base="http://127.0.0.1:8080";
    public static void main(String[] args){
        if(args.length>0)base=args[0];
        while(true){
            System.out.println("\n=== SORVETES ===\n1 Cadastrar produto\n2 Consultar estoque\n3 Registrar venda\n4 Fechamento diario\n5 Repor estoque (proposta TP4)\n0 Sair");
            if(!in.hasNextLine())return;
            try{switch(in.nextLine().trim()){
                case "1" -> request("POST","/produtos",form("nome",ask("Sabor"),"tipo",ask("PICOLE/MASSA").toUpperCase(),"preco",ask("Preco").replace(',','.'),"quantidade",ask("Quantidade")));
                case "2" -> request("GET","/produtos","");
                case "3" -> {request("GET","/produtos","");String id=ask("ID do produto"),q=ask("Quantidade"),f=ask("DINHEIRO/PIX").toUpperCase();String p=f.equals("DINHEIRO")?ask("Valor recebido").replace(',','.') : "";request("POST","/vendas",form("produtoId",id,"quantidade",q,"forma",f,"valorPago",p));}
                case "4" -> request("GET","/relatorios/fechamento?"+form("data",ask("Data AAAA-MM-DD")),"");
                case "5" -> {request("GET","/produtos","");request("PATCH","/produtos/"+UUID.fromString(ask("ID do produto"))+"/estoque",form("quantidade",ask("Quantidade adicionada")));}
                case "0" -> {return;}
                default -> System.out.println("Opcao invalida");
            }}catch(Exception e){System.out.println("Operacao nao concluida: "+e.getMessage());}
        }
    }
    static String ask(String label){System.out.print(label+": ");return in.nextLine().trim();}
    static String form(String... values){StringJoiner j=new StringJoiner("&");for(int i=0;i<values.length;i+=2)j.add(values[i]+"="+URLEncoder.encode(values[i+1],StandardCharsets.UTF_8));return j.toString();}
    static void request(String method,String path,String body) throws Exception {
        HttpRequest req=HttpRequest.newBuilder(URI.create(base+path)).timeout(Duration.ofSeconds(10)).header("Content-Type","application/x-www-form-urlencoded; charset=UTF-8").method(method,body.isEmpty()?HttpRequest.BodyPublishers.noBody():HttpRequest.BodyPublishers.ofString(body)).build();
        HttpResponse<String> res=http.send(req,HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        System.out.println("HTTP "+res.statusCode()+" | "+res.body());
        if(res.body().contains("\"estoqueBaixo\":true"))System.out.println("ATENCAO: produto(s) com estoque baixo (ate 5 unidades).");
    }
}
