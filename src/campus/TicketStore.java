package campus;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.*;
import java.util.*;

public final class TicketStore {
    private final Path file;
    private final Map<Long,Ticket> tickets = new LinkedHashMap<>();
    private long nextId = 1;
    public TicketStore(Path file) throws IOException {
        this.file = file.toAbsolutePath();
        if (Files.exists(this.file)) for (String line : Files.readAllLines(this.file, StandardCharsets.UTF_8)) {
            if (line.isBlank()) continue;
            String[] f = line.split("\t",-1);
            if (f.length != 13) throw new IOException("Invalid data record");
            var t = new Ticket(Long.parseLong(f[0]), dec(f[1]), dec(f[2]), dec(f[3]), dec(f[4]),
                Integer.parseInt(f[5]), Integer.parseInt(f[6]), Ticket.Status.valueOf(f[7]),
                Instant.parse(f[8]), Instant.parse(f[9]), dec(f[10]), Arrays.stream(f[12].split(",",-1)).map(TicketStore::dec).toList());
            if (!f[11].equals("1")) throw new IOException("Unsupported data version");
            tickets.put(t.id(),t); nextId = Math.max(nextId,t.id()+1);
        }
    }
    public synchronized List<Ticket> all() { return List.copyOf(tickets.values()); }
    public synchronized Ticket get(long id) { var t=tickets.get(id); if(t==null) throw new NoSuchElementException("Ticket not found"); return t; }
    public synchronized Ticket create(String student,String category,String title,String desc,int severity,int impact,Instant now) throws IOException {
        var t = new Ticket(nextId,student,category,title,desc,severity,impact,Ticket.Status.OPEN,now,now,"",List.of(now+" | Created"));
        tickets.put(t.id(),t);
        try { save(); } catch(IOException e) { tickets.remove(t.id()); throw e; }
        nextId++; return t;
    }
    public synchronized Ticket update(long id,Ticket.Status next,String note,Instant now) throws IOException {
        var old=get(id); var updated=old.transition(next,note,now); tickets.put(id,updated);
        try { save(); } catch(IOException e) { tickets.put(id,old); throw e; }
        return updated;
    }
    private static String enc(String s) { return Base64.getUrlEncoder().encodeToString(s.getBytes(StandardCharsets.UTF_8)); }
    private static String dec(String s) { return new String(Base64.getUrlDecoder().decode(s),StandardCharsets.UTF_8); }
    private void save() throws IOException {
        Files.createDirectories(file.getParent());
        Path tmp=Files.createTempFile(file.getParent(),"tickets-",".tmp");
        try {
            var lines=new ArrayList<String>();
            for(var t:tickets.values()) lines.add(String.join("\t",Long.toString(t.id()),enc(t.student()),enc(t.category()),enc(t.title()),enc(t.description()),Integer.toString(t.severity()),Integer.toString(t.impact()),t.status().name(),t.created().toString(),t.updated().toString(),enc(t.note()),"1",String.join(",",t.history().stream().map(TicketStore::enc).toList())));
            Files.write(tmp,lines,StandardCharsets.UTF_8);
            try { Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE); }
            catch(AtomicMoveNotSupportedException e) { Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING); }
        } finally { Files.deleteIfExists(tmp); }
    }
}
