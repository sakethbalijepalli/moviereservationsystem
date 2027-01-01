package com.saketh.moviereservationsystem.bootstrap;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
@Component
@ConditionalOnProperty(name = "demo.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DemoDataSeeder implements CommandLineRunner {
 private final JdbcTemplate jdbc;
 public DemoDataSeeder(JdbcTemplate jdbc){this.jdbc=jdbc;}
 public void run(String... args){ try{
  jdbc.update("insert into genres(id,name) overriding system value values(1,'Drama') on conflict(id) do nothing");
  jdbc.update("insert into movies(id,title,description,duration_minutes) overriding system value values(1,'Demo Movie','Seeded demo movie',120) on conflict(id) do nothing");
  jdbc.update("insert into movie_genre(movie_id,genre_id) values(1,1) on conflict do nothing");
  jdbc.update("insert into screens(id,name,total_seats) overriding system value values(1,'Screen 1',10) on conflict(id) do nothing");
  for(int i=1;i<=10;i++) jdbc.update("insert into seats(id,screen_id,row_label,seat_number) overriding system value values(?,1,'A',?) on conflict(id) do nothing",i,i);
  jdbc.update("insert into showtimes(id,movie_id,screen_id,start_time,end_time,price) overriding system value values(1,1,1,now()+interval '1 day',now()+interval '1 day 2 hours',250) on conflict(id) do nothing");
 }catch(Exception e){System.err.println("Demo seed failed: "+e.getMessage());} }
}
