package Carving_Catch.carvingcatch;



import Carving_Catch.carvingcatch.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminSeeder implements CommandLineRunner {

    private final UserRepository users;

    public AdminSeeder(UserRepository users) {
        this.users = users;
    }

    @Override
    public void run(String... args) {
        if (users.findByEmail("admin@carvingcatch.com").isEmpty()) {
            User admin = new User();
            admin.setName("Admin");
            admin.setEmail("admin@carvingcatch.com");
            admin.setPasswordHash(new BCryptPasswordEncoder().encode("Admin@123"));
            admin.setRole("admin");
            users.save(admin);
        }
    }
}
