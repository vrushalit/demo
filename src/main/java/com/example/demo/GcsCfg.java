package demo.src.main.java.com.example.demo;

import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GcsCfg {
    @Bean
    public Storage st() {
        return StorageOptions.getDefaultInstance().getService();
    }
}
