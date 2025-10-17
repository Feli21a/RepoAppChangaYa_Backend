package com.changaya.changaya_backend.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.changaya.changaya_backend.modelos.Rol;
import com.changaya.changaya_backend.modelos.Rubro;
import com.changaya.changaya_backend.repositorios.PerfilPublicoRepositorio;
import com.changaya.changaya_backend.repositorios.RolRepositorio;
import com.changaya.changaya_backend.repositorios.RubroRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioChangueroRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(
            RubroRepositorio rubroRepo,
            RolRepositorio rolRepo,
            UsuarioRepositorio usuarioRepo,
            UsuarioChangueroRepositorio changueroRepo,
            PerfilPublicoRepositorio perfilPublicoRepo) {

        return args -> {

            if (rubroRepo.count() == 0) {
                rubroRepo.save(new Rubro(null, "Electricista", "Instalación, reparación y mantenimiento de instalaciones eléctricas en hogares y comercios."));
                rubroRepo.save(new Rubro(null, "Plomero", "Solución de problemas de cañerías, grifos, sanitarios y sistemas de agua."));
                rubroRepo.save(new Rubro(null, "Pintor", "Pintura de interiores y exteriores, mantenimiento de paredes, techos y fachadas."));
                rubroRepo.save(new Rubro(null, "Jardinero", "Cuidado y diseño de jardines, césped, poda y mantenimiento de áreas verdes."));
                rubroRepo.save(new Rubro(null, "Carpintero", "Fabricación, reparación y restauración de muebles y estructuras de madera."));
                rubroRepo.save(new Rubro(null, "Gasista", "Instalación y reparación de cañerías y artefactos de gas."));
                rubroRepo.save(new Rubro(null, "Albañil", "Construcción, reparación y refacción de paredes, pisos y estructuras."));
                rubroRepo.save(new Rubro(null, "Cerrajero", "Apertura de cerraduras, duplicado de llaves, instalación y reparación de sistemas de seguridad."));
                rubroRepo.save(new Rubro(null, "Técnico en electrodomésticos", "Reparación y mantenimiento de electrodomésticos como heladeras, lavarropas y cocinas."));
                rubroRepo.save(new Rubro(null, "Técnico en informática", "Soporte técnico, reparación de PCs, instalación de software y redes."));
                rubroRepo.save(new Rubro(null, "Mudanzas", "Servicio de transporte y mudanza de muebles, objetos y pertenencias personales."));
                rubroRepo.save(new Rubro(null, "Limpieza", "Limpieza de hogares, oficinas, locales y espacios comunes."));
                rubroRepo.save(new Rubro(null, "Niñera", "Cuidado y acompañamiento de niños en el hogar."));
                rubroRepo.save(new Rubro(null, "Cuidado de adultos mayores", "Atención, acompañamiento y cuidado de personas mayores o dependientes."));
                rubroRepo.save(new Rubro(null, "Peluquero/Estilista", "Corte de cabello, peinados, maquillaje y estética personal."));
                rubroRepo.save(new Rubro(null, "Cocinero", "Preparación de alimentos en el hogar o eventos especiales."));
                rubroRepo.save(new Rubro(null, "Transporte", "Traslado de personas o mercaderías en vehículos particulares o utilitarios."));
                rubroRepo.save(new Rubro(null, "Mecánico", "Reparación y mantenimiento de automóviles, motos y vehículos en general."));
                rubroRepo.save(new Rubro(null, "Tapicero", "Reparación y tapizado de muebles, sillones y asientos."));
                rubroRepo.save(new Rubro(null, "Otros", "Servicios adicionales no contemplados en las categorías anteriores."));
                System.out.println("Rubros iniciales cargados correctamente.");
            }

            if (rolRepo.count() == 0) {
                rolRepo.save(new Rol(null, "CLIENTE", "Rol asignado a los usuarios que contratan changas y publican necesidades de servicio."));
                rolRepo.save(new Rol(null, "CHANGUERO", "Rol asignado a los trabajadores que ofrecen sus servicios y aceptan changas."));
                System.out.println("✅ Roles iniciales cargados correctamente.");
            }

            System.out.println("✅ Usuarios de prueba cargados correctamente.");
            System.out.println("👤 ClientePrueba → cliente.prueba@changaya.com / changaya123");
            System.out.println("👷 ChangueroPrueba → changuero.prueba@changaya.com / changaya123");
        };
    }
};
