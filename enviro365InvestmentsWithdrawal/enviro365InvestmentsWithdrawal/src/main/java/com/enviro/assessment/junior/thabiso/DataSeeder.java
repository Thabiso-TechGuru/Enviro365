package com.enviro.assessment.junior.thabiso;

import com.enviro.assessment.junior.thabiso.model.*;
import com.enviro.assessment.junior.thabiso.repository.AppUserRepository;
import com.enviro.assessment.junior.thabiso.repository.InvestorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final InvestorRepository investorRepository;
    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        // Guard both — skip entirely if data already exists
        if (investorRepository.count() > 0) {
            System.out.println("===========================================");
            System.out.println("Data already seeded — skipping.");
            System.out.println("===========================================");
            return;
        }

        List<Investor> investors = List.of(

                buildInvestor("6001015800082", "Thabo", "Nkosi",
                        "thabo.nkosi@enviro365.com", 70,
                        List.of(
                                product("Retirement Annuity", ProductType.RETIREMENT, "500000.00"),
                                product("Tax-Free Savings Account", ProductType.SAVINGS, "120000.00")
                        )),

                buildInvestor("9203155800081", "Lerato", "Dlamini",
                        "lerato.dlamini@enviro365.com", 33,
                        List.of(
                                product("Retirement Annuity", ProductType.RETIREMENT, "250000.00"),
                                product("Unit Trust Portfolio", ProductType.SAVINGS, "80000.00")
                        )),

                buildInvestor("8105126800083", "Sipho", "Mokoena",
                        "sipho.mokoena@enviro365.com", 45,
                        List.of(
                                product("Money Market Fund", ProductType.SAVINGS, "60000.00")
                        )),

                buildInvestor("5707220800084", "Nomvula", "Zulu",
                        "nomvula.zulu@enviro365.com", 68,
                        List.of(
                                product("Living Annuity", ProductType.RETIREMENT, "750000.00")
                        )),

                buildInvestor("7402145800085", "Johan", "van der Merwe",
                        "johan.van.der.merwe@enviro365.com", 52,
                        List.of(
                                product("Retirement Annuity", ProductType.RETIREMENT, "320000.00"),
                                product("Endowment Policy", ProductType.SAVINGS, "95000.00")
                        )),

                buildInvestor("9701015800086", "Aisha", "Patel",
                        "aisha.patel@enviro365.com", 29,
                        List.of(
                                product("Tax-Free Savings Account", ProductType.SAVINGS, "45000.00")
                        )),

                buildInvestor("4502285800087", "David", "Botha",
                        "david.botha@enviro365.com", 81,
                        List.of(
                                product("Retirement Annuity", ProductType.RETIREMENT, "1000000.00"),
                                product("Unit Trust Portfolio", ProductType.SAVINGS, "200000.00")
                        )),

                buildInvestor("0203015800088", "Zanele", "Khumalo",
                        "zanele.khumalo@enviro365.com", 24,
                        List.of(
                                product("Tax-Free Savings Account", ProductType.SAVINGS, "15000.00")
                        )),

                buildInvestor("6005305800089", "Pieter", "Steyn",
                        "pieter.steyn@enviro365.com", 66,
                        List.of(
                                product("Retirement Annuity", ProductType.RETIREMENT, "410000.00")
                        )),

                buildInvestor("8809125800080", "Naledi", "Mahlangu",
                        "naledi.mahlangu@enviro365.com", 38,
                        List.of(
                                product("Retirement Annuity", ProductType.RETIREMENT, "180000.00"),
                                product("Money Market Fund", ProductType.SAVINGS, "55000.00")
                        ))
        );

        investorRepository.saveAll(investors);

        // Build one AppUser per investor using the in-memory list
        List<AppUser> users = investors.stream().map(investor -> {
            AppUser user = new AppUser();
            user.setEmail(investor.getEmail()); // same email — no duplication
            user.setPassword(passwordEncoder.encode("Password@123"));
            user.setInvestor(investor);
            return user;
        }).toList();

        appUserRepository.saveAll(users);

        System.out.println("===========================================");
        System.out.println("Sample data seeded — 10 investors:");
        investors.forEach(inv -> {
            String eligibility = inv.getAge() > 65
                    ? "CAN withdraw from retirement"
                    : "CANNOT withdraw from retirement";
            System.out.printf("  %-25s age %-3d | login: %-40s | pass: Password@123 | %s%n",
                    inv.getFirstName() + " " + inv.getLastName(),
                    inv.getAge(),
                    inv.getEmail(),
                    eligibility);
        });
        System.out.println("===========================================");
    }

    /**
     * Builds an Investor with the given details and links
     * each product back to the investor (required for the
     * ManyToOne relationship on InvestmentProduct).
     */
    private Investor buildInvestor(String idNumber, String firstName, String lastName,
                                   String email, int age, List<InvestmentProduct> products) {
        Investor investor = Investor.builder()
                .idNumber(idNumber)
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .age(age)
                .build();
        products.forEach(p -> p.setInvestor(investor));
        investor.setProducts(products);
        return investor;
    }

    /**
     * Builds an InvestmentProduct. The investor link is set
     * later in buildInvestor() once the investor object exists.
     */
    private InvestmentProduct product(String name, ProductType type, String balance) {
        return InvestmentProduct.builder()
                .productName(name)
                .productType(type)
                .currentBalance(new BigDecimal(balance))
                .build();
    }
}