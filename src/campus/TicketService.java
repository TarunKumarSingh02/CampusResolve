package campus;

import java.io.*;
import java.time.*;
import java.util.*;

public final class TicketService {
    public static final Set<String> CATEGORIES = Set.of("Infrastructure","Hostel","IT & Network","Academics","Sanitation","Safety","Other");
    private final TicketStore store;
    private final Clock clock;
    public TicketService(TicketStore store,Clock clock) { this.store=store; this.clock=clock; }
    public Instant now() { return clock.instant(); }
    public List<Ticket> list() {
        Instant now=now();
        return store.all().stream().sorted(Comparator.comparing((Ticket t)->t.status()==Ticket.Status.RESOLVED).thenComparing(Comparator.comparingInt((Ticket t)->t.score(now)).reversed()).thenComparing(Ticket::created)).toList();
    }
    public Ticket get(long id) { return store.get(id); }
    public Ticket create(Map<String,String> f) throws IOException {
        String student=required(f,"student",80), category=required(f,"category",40), title=required(f,"title",120), description=required(f,"description",2000);
        if(!CATEGORIES.contains(category)) throw new IllegalArgumentException("Invalid category");
        return store.create(student,category,title,description,scale(f,"severity"),scale(f,"impact"),now());
    }
    public Ticket update(long id,Map<String,String> f) throws IOException {
        String note=f.getOrDefault("note","").strip();
        if(note.length()>1000) throw new IllegalArgumentException("Note too long");
        Ticket.Status next;
        try { next=Ticket.Status.valueOf(f.getOrDefault("status","")); } catch(IllegalArgumentException e) { throw new IllegalArgumentException("Invalid status"); }
        return store.update(id,next,note,now());
    }
    private static String required(Map<String,String> f,String key,int max) {
        String v=f.getOrDefault(key,"").strip();
        if(v.isEmpty()||v.length()>max) throw new IllegalArgumentException(key+" must contain 1–"+max+" characters"); return v;
    }
    private static int scale(Map<String,String> f,String key) {
        int n; try {n=Integer.parseInt(f.getOrDefault(key,""));} catch(NumberFormatException e) {throw new IllegalArgumentException(key+" must be an integer from 1 to 5");}
        if(n<1||n>5) throw new IllegalArgumentException(key+" must be from 1 to 5"); return n;
    }
}
