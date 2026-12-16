package campus;

import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;

public final class Main {
    public static void main(String[] args) throws IOException {
        int port=args.length>0?Integer.parseInt(args[0]):8080;
        var service=new TicketService(new TicketStore(Path.of(args.length>1?args[1]:"data/tickets.tsv")),Clock.systemUTC());
        var server=HttpServer.create(new InetSocketAddress("127.0.0.1",port),0);
        server.createContext("/api/",e->api(e,service));
        server.createContext("/",Main::staticFile);
        server.setExecutor(Executors.newFixedThreadPool(8)); server.start();
        System.out.println("CampusResolve running at http://localhost:"+server.getAddress().getPort()+" (local demonstration only)");
    }
    private static void api(HttpExchange e,TicketService s) throws IOException {
        try {
            String path=e.getRequestURI().getPath(), method=e.getRequestMethod();
            if(path.equals("/api/tickets")) {
                if(method.equals("GET")) {var now=s.now();send(e,200,s.list().stream().map(t->Json.ticket(t,now)).toList());}
                else if(method.equals("POST")) send(e,201,Json.ticket(s.create(form(e)),s.now()));
                else send(e,405,Map.of("error","Method not allowed"));
            } else if(path.matches("/api/tickets/[0-9]+")) {
                long id=Long.parseLong(path.substring("/api/tickets/".length()));
                if(method.equals("GET")) send(e,200,Json.ticket(s.get(id),s.now()));
                else if(method.equals("POST")) send(e,200,Json.ticket(s.update(id,form(e)),s.now()));
                else send(e,405,Map.of("error","Method not allowed"));
            } else if(path.equals("/api/stats")&&method.equals("GET")) {
                var list=s.list(); var now=s.now(); var byCategory=new TreeMap<String,Long>();
                for(var t:list) byCategory.merge(t.category(),1L,Long::sum);
                long resolved=list.stream().filter(t->t.status()==Ticket.Status.RESOLVED).count();
                send(e,200,Map.of("total",list.size(),"active",list.size()-resolved,"resolved",resolved,"overdue",list.stream().filter(t->t.overdue(now)).count(),"byCategory",byCategory));
            } else send(e,404,Map.of("error","Endpoint not found"));
        } catch(IllegalArgumentException ex) {send(e,400,Map.of("error",ex.getMessage()));}
          catch(NoSuchElementException ex) {send(e,404,Map.of("error",ex.getMessage()));}
          catch(IOException ex) {send(e,500,Map.of("error","Storage or request failure"));}
        finally {e.close();}
    }
    private static Map<String,String> form(HttpExchange e) throws IOException {
        String contentType=e.getRequestHeaders().getFirst("Content-Type");
        if(contentType==null||!contentType.toLowerCase(Locale.ROOT).startsWith("application/x-www-form-urlencoded")) throw new IllegalArgumentException("Expected URL-encoded form");
        byte[] data=e.getRequestBody().readNBytes(32769); if(data.length>32768)throw new IllegalArgumentException("Request too large");
        var m=new HashMap<String,String>(); for(String pair:new String(data,StandardCharsets.UTF_8).split("&")) {String[] kv=pair.split("=",2); if(kv.length==2)m.put(URLDecoder.decode(kv[0],StandardCharsets.UTF_8),URLDecoder.decode(kv[1],StandardCharsets.UTF_8));}return m;
    }
    private static void send(HttpExchange e,int status,Object value) throws IOException {
        byte[] bytes=Json.encode(value).getBytes(StandardCharsets.UTF_8); e.getResponseHeaders().set("Content-Type","application/json; charset=utf-8"); e.getResponseHeaders().set("Cache-Control","no-store"); e.getResponseHeaders().set("X-Content-Type-Options","nosniff"); e.sendResponseHeaders(status,bytes.length);e.getResponseBody().write(bytes);
    }
    private static void staticFile(HttpExchange e) throws IOException {
        try {
            String path=e.getRequestURI().getPath(); String name=switch(path){case "/","/index.html"->"index.html";case "/style.css"->"style.css";case "/app.js"->"app.js";default->null;};
            if(name==null){send(e,404,Map.of("error","Not found"));return;}
            if(!e.getRequestMethod().equals("GET")){send(e,405,Map.of("error","Method not allowed"));return;}
            byte[] data=Files.readAllBytes(Path.of("web",name)); e.getResponseHeaders().set("Content-Type",name.endsWith("css")?"text/css; charset=utf-8":name.endsWith("js")?"text/javascript; charset=utf-8":"text/html; charset=utf-8");e.getResponseHeaders().set("X-Content-Type-Options","nosniff");e.getResponseHeaders().set("Content-Security-Policy","default-src 'self'; object-src 'none'; base-uri 'none'; frame-ancestors 'none'");e.sendResponseHeaders(200,data.length);e.getResponseBody().write(data);
        }finally{e.close();}
    }
}
