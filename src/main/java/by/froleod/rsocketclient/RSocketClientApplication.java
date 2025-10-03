package by.froleod.rsocketclient;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.messaging.rsocket.RSocketRequester;
import reactor.core.publisher.Flux;

import java.time.Duration;

@SpringBootApplication
public class RSocketClientApplication {

    public static void main(String[] args) {
        SpringApplication.run(RSocketClientApplication.class, args);
    }


    @Bean
    CommandLineRunner demo(RSocketRequester.Builder builder) {
        return args -> {
            RSocketRequester requester = builder.tcp("localhost", 7001);

            // Request-Response
            requester.route("ask")
                    .data("Что такое ОСАГО?")
                    .retrieveMono(String.class)
                    .subscribe(System.out::println);

            // Fire-and-Forget
            requester.route("log")
                    .data("Клиент оставил заявку на КАСКО")
                    .send()
                    .subscribe();

            // Request-Stream
            requester.route("faq")
                    .retrieveFlux(String.class)
                    .subscribe(faq -> System.out.println("FAQ: " + faq));

            // Channel
            requester.route("chat")
                    .data(Flux.interval(Duration.ofSeconds(2))
                            .map(i -> "Сообщение #" + i)
                            .take(5))
                    .retrieveFlux(String.class)
                    .subscribe(System.out::println);
            Thread.sleep(1000000000);
        };
    }

}
