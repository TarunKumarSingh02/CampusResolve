package campus;

import java.time.*;
import java.util.*;

final class Json {
    static String encode(Object v) {
        if(v==null) return "null";
        if(v instanceof Number || v instanceof Boolean) return v.toString();
        if(v instanceof Map<?,?> m) {var j=new StringJoiner(",","{","}"); m.forEach((k,x)->j.add(encode(k.toString())+":"+encode(x))); return j.toString();}
        if(v instanceof Iterable<?> it) {var j=new StringJoiner(",","[","]"); it.forEach(x->j.add(encode(x))); return j.toString();}
        var b=new StringBuilder("\""); for(char c:v.toString().toCharArray()) switch(c) {
            case '"' -> b.append("\\\""); case '\\' -> b.append("\\\\"); case '\n' -> b.append("\\n"); case '\r' -> b.append("\\r"); case '\t' -> b.append("\\t"); default -> {if(c<32)b.append(String.format("\\u%04x",(int)c));else b.append(c);}
        } return b.append('"').toString();
    }
    static Map<String,Object> ticket(Ticket t,Instant now) {
        var m=new LinkedHashMap<String,Object>();
        m.put("id",t.id());m.put("student",t.student());m.put("category",t.category());m.put("title",t.title());m.put("description",t.description());m.put("severity",t.severity());m.put("impact",t.impact());m.put("status",t.status());m.put("created",t.created());m.put("updated",t.updated());m.put("note",t.note());m.put("history",t.history());m.put("score",t.score(now));m.put("priority",t.priority(now));m.put("deadline",t.deadline());m.put("overdue",t.overdue(now));return m;
    }
}
