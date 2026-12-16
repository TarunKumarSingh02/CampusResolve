import campus.*;
import java.nio.file.*;
import java.time.*;
import java.util.*;
public class TestSuite {
    static int count=0;
    static void check(boolean b,String name){if(!b)throw new AssertionError(name);System.out.println("PASS: "+name);count++;}
    static void rejects(Runnable r,String name){try{r.run();}catch(IllegalArgumentException e){check(true,name);return;}throw new AssertionError(name);}
    public static void main(String[] args)throws Exception{
        Path dir=Files.createTempDirectory("campus-test");Path file=dir.resolve("tickets.tsv");Instant now=Instant.parse("2026-01-01T00:00:00Z");
        var store=new TicketStore(file);var s=new TicketService(store,Clock.fixed(now,ZoneOffset.UTC));
        var fields=new HashMap<>(Map.of("student","Demo Student","category","Safety","title","Broken stair","description","Danger\nNear lab","severity","5","impact","5"));
        var t=s.create(fields);check(t.score(now)==95,"initial score");check(t.priority(now).equals("CRITICAL"),"critical classification");check(t.deadline().equals(now.plus(Duration.ofHours(12))),"critical SLA");check(t.overdue(now.plus(Duration.ofHours(13))),"overdue detection");check(t.score(now.plus(Duration.ofDays(20)))==100,"score cap");
        rejects(()->t.transition(Ticket.Status.RESOLVED,"done",now),"reject invalid transition");
        var in=s.update(t.id(),Map.of("status","IN_PROGRESS"));rejects(()->in.transition(Ticket.Status.RESOLVED,"",now),"require resolution note");
        var resolved=s.update(t.id(),Map.of("status","RESOLVED","note","Stair fixed"));check(!resolved.overdue(now.plus(Duration.ofDays(2))),"resolved not overdue");
        var re=s.update(t.id(),Map.of("status","REOPENED","note","Still broken"));check(re.history().size()==4,"audit log retained");
        fields.put("severity","1");fields.put("impact","1");var low=s.create(fields);check(low.priority(now).equals("LOW"),"low classification");check(low.score(now.plus(Duration.ofDays(5)))==29,"aging bonus");check(s.list().get(0).id()==t.id(),"priority ordering");
        fields.put("severity","6");rejects(()->{try{s.create(fields);}catch(java.io.IOException e){throw new RuntimeException(e);}},"validate severity");
        var reload=new TicketStore(file);check(reload.all().size()==2&&reload.get(t.id()).history().size()==4&&reload.get(t.id()).description().contains("\n"),"persistence round trip");
        Files.delete(file);Files.delete(dir);System.out.println(count+" tests passed.");
    }
}
