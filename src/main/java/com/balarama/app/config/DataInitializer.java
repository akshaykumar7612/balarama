package com.balarama.app.config;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.balarama.app.model.DroneBooking;
import com.balarama.app.model.MachineDriver;
import com.balarama.app.model.MachineRegistry;
import com.balarama.app.model.MachineServiceArea;
import com.balarama.app.model.PincodeMaster;
import com.balarama.app.model.Role;
import com.balarama.app.model.User;
import com.balarama.app.model.enums.DriverType;
import com.balarama.app.model.enums.SprayAreaUnit;
import com.balarama.app.repository.DroneBookingRepository;
import com.balarama.app.repository.MachineDriverRepository;
import com.balarama.app.repository.MachineRegistryRepository;
import com.balarama.app.repository.MachineServiceAreaRepository;
import com.balarama.app.repository.PincodeMasterRepository;
import com.balarama.app.repository.RoleRepository;
import com.balarama.app.repository.UserRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RoleRepository roleRepository;
    
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MachineRegistryRepository machineRegistryRepository;

    @Autowired
    private PincodeMasterRepository pincodeMasterRepository;

    @Autowired
    private MachineServiceAreaRepository machineServiceAreaRepository;

    @Autowired
    private DroneBookingRepository droneBookingRepository;

    @Autowired
    private MachineDriverRepository machineDriverRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Initialize roles
        initRoles();
        
        // Initialize users
        initUsers();
        
        // Initialize machines
        initMachines();

        // Initialize pincodes
        initPincodeMasters();

        // Initialize machine coverage
        initMachineCoverage();

        // Initialize machine drivers
        initMachineDrivers();

        // Initialize drone booking demo
        initDroneBooking();
    }

    private void initRoles() {
        if (roleRepository.count() == 0) {
            Role userRole = new Role();
            userRole.setName(Role.ERole.ROLE_BUYER);
            roleRepository.save(userRole);

            Role modRole = new Role();
            modRole.setName(Role.ERole.ROLE_SELLER);
            roleRepository.save(modRole);

            Role adminRole = new Role();
            adminRole.setName(Role.ERole.ROLE_ADMIN);
            roleRepository.save(adminRole);
        }
    }
    
    private void initUsers() {
        if (userRepository.count() > 0) return;

        Role buyerRole = roleRepository.findByName(Role.ERole.ROLE_BUYER)
                .orElseThrow(() -> new RuntimeException("Role not found: ROLE_BUYER"));
        Role sellerRole = roleRepository.findByName(Role.ERole.ROLE_SELLER)
                .orElseThrow(() -> new RuntimeException("Role not found: ROLE_SELLER"));

        User buyer = new User();
        buyer.setUsername("buyer1");
        buyer.setEmail("buyer1@example.com");
        buyer.setPassword(passwordEncoder.encode("password123"));
        buyer.setFullName("Buyer One");
        buyer.setMobile("5550001111"); // set mobile
        buyer.setRoles(Set.of(buyerRole));

        User seller = new User();
        seller.setUsername("seller1");
        seller.setEmail("seller1@example.com");
        seller.setPassword(passwordEncoder.encode("password123"));
        seller.setFullName("Seller One");
        seller.setMobile("5550002222"); // set mobile
        seller.setRoles(Set.of(sellerRole));

        userRepository.save(buyer);
        userRepository.save(seller);
    }

    private void initMachines() {
        User seller = userRepository.findByUsername("seller1")
                .orElseThrow(() -> new RuntimeException("Seller not found: seller1"));

        if (machineRegistryRepository.findByMachineId("MACHINE001").isEmpty()) {
            MachineRegistry machine = new MachineRegistry();
            machine.setMachineId("MACHINE001");
            machine.setMachineName("Tractor X");
            machine.setMachineType("Tractor");
            machine.setManufacturingYear(2020);
            machine.setHorsepower(150);
            machine.setSeller(seller);

            machineRegistryRepository.save(machine);
        }

        if (machineRegistryRepository.findByMachineId("MACHINEX").isEmpty()) {
            MachineRegistry machineX = new MachineRegistry();
            machineX.setMachineId("MACHINEX");
            machineX.setMachineName("Machine X");
            machineX.setMachineType("Harvester");
            machineX.setManufacturingYear(2022);
            machineX.setHorsepower(180);
            machineX.setSeller(seller);

            machineRegistryRepository.save(machineX);
        }
    }

    private void initPincodeMasters() {
        if (pincodeMasterRepository.count() > 0) {
            return;
        }

        PincodeMaster bengaluru = new PincodeMaster();
        bengaluru.setPincode("560001");
        bengaluru.setDistrict("Bengaluru Urban");
        bengaluru.setState("Karnataka");
        bengaluru.getAreas().addAll(List.of("MG Road", "Brigade Road", "Residency Road"));

        PincodeMaster mysuru = new PincodeMaster();
        mysuru.setPincode("570001");
        mysuru.setDistrict("Mysuru");
        mysuru.setState("Karnataka");
        mysuru.getAreas().addAll(List.of("Devaraja Mohalla", "Lashkar Mohalla"));

        pincodeMasterRepository.save(bengaluru);
        pincodeMasterRepository.save(mysuru);
    }

    private void initMachineCoverage() {
        if (machineServiceAreaRepository.count() > 0) {
            return;
        }

        MachineRegistry machineX = machineRegistryRepository.findByMachineId("MACHINEX")
                .orElseThrow(() -> new RuntimeException("Machine not found: MACHINEX"));

        PincodeMaster bengaluru = pincodeMasterRepository.findByPincode("560001")
                .orElseThrow(() -> new RuntimeException("Pincode master not found: 560001"));
        PincodeMaster mysuru = pincodeMasterRepository.findByPincode("570001")
                .orElseThrow(() -> new RuntimeException("Pincode master not found: 570001"));

        createServiceArea(machineX, bengaluru, "MSA-BLR-01", "MG Road", 15.0, new BigDecimal("2500.00"), true);
        createServiceArea(machineX, bengaluru, "MSA-BLR-02", "Brigade Road", 20.0, new BigDecimal("2700.00"), true);
        createServiceArea(machineX, mysuru, "MSA-MYS-01", "Devaraja Mohalla", 25.0, new BigDecimal("3000.00"), true);
    }

    private void createServiceArea(MachineRegistry machine,
                                   PincodeMaster master,
                                   String machineServiceAreaId,
                                   String area,
                                   double radiusKm,
                                   BigDecimal pricing,
                                   boolean available) {
        MachineServiceArea serviceArea = new MachineServiceArea();
        serviceArea.setMachineServiceAreaId(machineServiceAreaId);
        serviceArea.setMachine(machine);
        serviceArea.setPincodeMaster(master);
        serviceArea.setArea(area);
        serviceArea.setDistrict(master.getDistrict());
        serviceArea.setState(master.getState());
        serviceArea.setServiceRadiusKm(radiusKm);
        serviceArea.setPricing(pricing);
        serviceArea.setAvailable(available);

        machineServiceAreaRepository.save(serviceArea);
    }

    private void initDroneBooking() {
        if (droneBookingRepository.count() > 0) {
            return;
        }

        DroneBooking booking = new DroneBooking();
        booking.setBookingReference("DRN-DEMO-001");
        booking.setBookingDate(LocalDate.now().plusDays(1));
        booking.setStartTime(LocalTime.of(9, 30));
        booking.setDurationMinutes(45);
        booking.setPincode("560001");
        booking.setSprayAreaInAcres(1.5);
        booking.setAreaUnit(SprayAreaUnit.ACRES);
        booking.setNotes("Seeded booking for demo and testing");
        booking.setActive(Boolean.TRUE);

        droneBookingRepository.save(booking);
    }

    @Transactional
    private void initMachineDrivers() {
        if (machineDriverRepository.count() > 0) {
            return;
        }

        MachineRegistry machine = machineRegistryRepository.findByMachineId("MACHINEX")
            .orElseThrow(() -> new RuntimeException("Machine not found: MACHINEX"));

        User seller = userRepository.findById(machine.getSeller().getId())
            .orElseThrow(() -> new RuntimeException("Seller not found for machine: " + machine.getMachineId()));

        MachineDriver selfDriver = new MachineDriver();
        selfDriver.setMachine(machine);
        selfDriver.setDriverType(DriverType.SELF);
        selfDriver.setDriverName(seller.getFullName());
        selfDriver.setDriverMobile(seller.getMobile());
        machineDriverRepository.save(selfDriver);

        MachineDriver hiredDriver = new MachineDriver();
        hiredDriver.setMachine(machine);
        hiredDriver.setDriverType(DriverType.OTHER);
        hiredDriver.setDriverName("Ramesh Kumar");
        hiredDriver.setDriverMobile("9990011223");
        machineDriverRepository.save(hiredDriver);
    }
}