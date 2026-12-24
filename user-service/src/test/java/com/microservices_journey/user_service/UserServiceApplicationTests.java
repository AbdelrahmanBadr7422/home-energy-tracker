
package com.microservices_journey.user_service;

import com.microservices_journey.user_service.entity.User;
import com.microservices_journey.user_service.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@SpringBootTest
class UserServiceApplicationTests {

    @Autowired
    private UserRepository userRepository;

    @Test
    void contextLoads() {
    }

    @Test
    void createUsers() {

        List<User> users = List.of(
                User.builder()
                        .name("Ahmed")
                        .surname("Hassan")
                        .email("ahmed.hassan@gmail.com")
                        .address("Nasr City, Cairo, Egypt")
                        .alerting(true)
                        .energyAlertingThreshold(new BigDecimal("500.00"))
                        .build(),

                User.builder()
                        .name("Mohamed")
                        .surname("Ibrahim")
                        .email("mohamed.ibrahim@gmail.com")
                        .address("Maadi, Cairo, Egypt")
                        .alerting(true)
                        .energyAlertingThreshold(new BigDecimal("750.00"))
                        .build(),

                User.builder()
                        .name("Omar")
                        .surname("Khaled")
                        .email("omar.khaled@gmail.com")
                        .address("Sheikh Zayed, Giza, Egypt")
                        .alerting(false)
                        .energyAlertingThreshold(new BigDecimal("1000.00"))
                        .build(),

                User.builder()
                        .name("Youssef")
                        .surname("Mahmoud")
                        .email("youssef.mahmoud@gmail.com")
                        .address("6th of October, Giza, Egypt")
                        .alerting(true)
                        .energyAlertingThreshold(new BigDecimal("600.00"))
                        .build(),

                User.builder()
                        .name("Mostafa")
                        .surname("Ali")
                        .email("mostafa.ali@gmail.com")
                        .address("Heliopolis, Cairo, Egypt")
                        .alerting(false)
                        .energyAlertingThreshold(new BigDecimal("1200.00"))
                        .build(),

                User.builder()
                        .name("Karim")
                        .surname("Adel")
                        .email("karim.adel@gmail.com")
                        .address("Smouha, Alexandria, Egypt")
                        .alerting(true)
                        .energyAlertingThreshold(new BigDecimal("850.00"))
                        .build(),

                User.builder()
                        .name("Mahmoud")
                        .surname("Samir")
                        .email("mahmoud.samir@gmail.com")
                        .address("Stanley, Alexandria, Egypt")
                        .alerting(true)
                        .energyAlertingThreshold(new BigDecimal("450.00"))
                        .build(),

                User.builder()
                        .name("Amr")
                        .surname("Tarek")
                        .email("amr.tarek@gmail.com")
                        .address("Mansoura, Dakahlia, Egypt")
                        .alerting(false)
                        .energyAlertingThreshold(new BigDecimal("900.00"))
                        .build(),

                User.builder()
                        .name("Ali")
                        .surname("Mostafa")
                        .email("ali.mostafa@gmail.com")
                        .address("Zamalek, Cairo, Egypt")
                        .alerting(true)
                        .energyAlertingThreshold(new BigDecimal("700.00"))
                        .build(),

                User.builder()
                        .name("Omar")
                        .surname("Ahmed")
                        .email("omar.ahmed@gmail.com")
                        .address("New Cairo, Cairo, Egypt")
                        .alerting(true)
                        .energyAlertingThreshold(new BigDecimal("1100.00"))
                        .build(),

                User.builder()
                        .name("Hassan")
                        .surname("Fathy")
                        .email("hassan.fathy@gmail.com")
                        .address("Tanta, Gharbia, Egypt")
                        .alerting(false)
                        .energyAlertingThreshold(new BigDecimal("550.00"))
                        .build(),

                User.builder()
                        .name("Khaled")
                        .surname("Nabil")
                        .email("khaled.nabil@gmail.com")
                        .address("Mokattam, Cairo, Egypt")
                        .alerting(true)
                        .energyAlertingThreshold(new BigDecimal("950.00"))
                        .build(),

                User.builder()
                        .name("Yassin")
                        .surname("Sherif")
                        .email("yassin.sherif@gmail.com")
                        .address("Agouza, Giza, Egypt")
                        .alerting(false)
                        .energyAlertingThreshold(new BigDecimal("800.00"))
                        .build(),

                User.builder()
                        .name("Adham")
                        .surname("Wael")
                        .email("adham.wael@gmail.com")
                        .address("Nasr City, Cairo, Egypt")
                        .alerting(true)
                        .energyAlertingThreshold(new BigDecimal("650.00"))
                        .build(),

                User.builder()
                        .name("Seif")
                        .surname("Mohamed")
                        .email("seif.mohamed@gmail.com")
                        .address("Faisal, Giza, Egypt")
                        .alerting(true)
                        .energyAlertingThreshold(new BigDecimal("400.00"))
                        .build(),

                User.builder()
                        .name("Ziad")
                        .surname("Ashraf")
                        .email("ziad.ashraf@gmail.com")
                        .address("Borg El Arab, Alexandria, Egypt")
                        .alerting(false)
                        .energyAlertingThreshold(new BigDecimal("1300.00"))
                        .build(),

                User.builder()
                        .name("Tamer")
                        .surname("Hussein")
                        .email("tamer.hussein@gmail.com")
                        .address("Dokki, Giza, Egypt")
                        .alerting(true)
                        .energyAlertingThreshold(new BigDecimal("720.00"))
                        .build(),

                User.builder()
                        .name("Ramy")
                        .surname("Emad")
                        .email("ramy.emad@gmail.com")
                        .address("Shorouk City, Cairo, Egypt")
                        .alerting(false)
                        .energyAlertingThreshold(new BigDecimal("1500.00"))
                        .build(),

                User.builder()
                        .name("Nour")
                        .surname("Ahmed")
                        .email("nour.ahmed@gmail.com")
                        .address("Mansoura, Dakahlia, Egypt")
                        .alerting(true)
                        .energyAlertingThreshold(new BigDecimal("580.00"))
                        .build(),

                User.builder()
                        .name("Mariam")
                        .surname("Mohamed")
                        .email("mariam.mohamed@gmail.com")
                        .address("New Cairo, Cairo, Egypt")
                        .alerting(true)
                        .energyAlertingThreshold(new BigDecimal("680.00"))
                        .build(),

                User.builder()
                        .name("Salma")
                        .surname("Hany")
                        .email("salma.hany@gmail.com")
                        .address("Maadi, Cairo, Egypt")
                        .alerting(false)
                        .energyAlertingThreshold(new BigDecimal("900.00"))
                        .build(),

                User.builder()
                        .name("Farah")
                        .surname("Ossama")
                        .email("farah.ossama@gmail.com")
                        .address("Smouha, Alexandria, Egypt")
                        .alerting(true)
                        .energyAlertingThreshold(new BigDecimal("750.00"))
                        .build(),

                User.builder()
                        .name("Layla")
                        .surname("Samir")
                        .email("layla.samir@gmail.com")
                        .address("Heliopolis, Cairo, Egypt")
                        .alerting(true)
                        .energyAlertingThreshold(new BigDecimal("620.00"))
                        .build(),

                User.builder()
                        .name("Hana")
                        .surname("Tarek")
                        .email("hana.tarek@gmail.com")
                        .address("Zagazig, Sharqia, Egypt")
                        .alerting(false)
                        .energyAlertingThreshold(new BigDecimal("1050.00"))
                        .build(),

                User.builder()
                        .name("Malak")
                        .surname("Karim")
                        .email("malak.karim@gmail.com")
                        .address("Sheikh Zayed, Giza, Egypt")
                        .alerting(true)
                        .energyAlertingThreshold(new BigDecimal("480.00"))
                        .build()
        );

        userRepository.saveAll(users);

        log.info("Successfully populated {} users", users.size());

    }
}
