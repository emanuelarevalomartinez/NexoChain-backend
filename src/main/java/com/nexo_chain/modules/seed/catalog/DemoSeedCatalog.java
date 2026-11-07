package com.nexo_chain.modules.seed.catalog;

import com.nexo_chain.modules.boxes.enums.BoxStatus;
import com.nexo_chain.modules.companies.enums.CompanyStatus;
import com.nexo_chain.modules.lots.enums.LotQuality;
import com.nexo_chain.modules.lots.enums.LotStatus;
import com.nexo_chain.modules.pallets.enums.PalletStatus;
import com.nexo_chain.modules.products.enums.UnitOfMeasure;
import com.nexo_chain.modules.users.enums.UserRole;

import java.math.BigDecimal;
import java.util.List;

public final class DemoSeedCatalog {

    private DemoSeedCatalog() {
    }

    public static final String AGRO = "agro";
    public static final String CARIBE = "caribe";
    public static final String LOGISTICA = "logistica";
    public static final String EMPAQUES = "empaques";
    public static final String HORIZONTE = "horizonte";

    public static final String DEMO_PASSWORD = "passwordS5*";

    public record CompanySeed(
            String key,
            String name,
            String taxIdentifier,
            String email,
            String phone,
            String address,
            CompanyStatus status
    ) {
    }

    public record UserSeed(
            String companyKey,
            String fullName,
            String email,
            UserRole role,
            boolean active
    ) {
    }

    public record CategorySeed(
            String companyKey,
            String name,
            String description,
            boolean active
    ) {
    }

    public record ProductSeed(
            String companyKey,
            String categoryName,
            String sku,
            String name,
            String description,
            UnitOfMeasure unitOfMeasure,
            boolean active
    ) {
    }

    public record ComponentSeed(
            String companyKey,
            String productSku,
            String componentSku,
            BigDecimal quantity
    ) {
    }

    public record LotSeed(
            String companyKey,
            String productSku,
            String lotCode,
            LotStatus status,
            LotQuality quality,
            BigDecimal initialQuantity,
            int manufactureDaysAgo,
            int expirationDaysFromNow
    ) {
    }

    public record BoxSeed(
            String companyKey,
            String boxCode,
            BoxStatus status,
            List<String> lotCodes
    ) {
    }

    public record PalletSeed(
            String companyKey,
            String palletCode,
            PalletStatus status,
            List<String> boxCodes
    ) {
    }

    public record ShipmentItemSeed(
            String lotCode,
            BigDecimal quantityDispatched
    ) {
    }

    public record ShipmentSeed(
            String shipmentCode,
            String originCompanyKey,
            String destinationCompanyKey,
            String previousCompanyKey,
            String status,
            String notes,
            int createdDaysAgo,
            List<ShipmentItemSeed> items
    ) {
    }

    public static final List<CompanySeed> COMPANIES = List.of(
            new CompanySeed(
                    AGRO,
                    "AgroAndes SRL",
                    "900100001-1",
                    "contacto@agroandes.demo",
                    "+57 300 100 0001",
                    "Km 5 Vía Rural, Antioquia",
                    CompanyStatus.ACTIVE
            ),
            new CompanySeed(
                    CARIBE,
                    "Frutas del Caribe SA",
                    "900100002-2",
                    "contacto@frutasdelcaribe.demo",
                    "+57 300 100 0002",
                    "Zona Franca, Cartagena",
                    CompanyStatus.ACTIVE
            ),
            new CompanySeed(
                    LOGISTICA,
                    "Logística Central SA",
                    "900100003-3",
                    "contacto@logisticacentral.demo",
                    "+57 300 100 0003",
                    "Bodega 12, Bogotá",
                    CompanyStatus.ACTIVE
            ),
            new CompanySeed(
                    EMPAQUES,
                    "Empaques del Norte SRL",
                    "900100004-4",
                    "contacto@empaquesnorte.demo",
                    "+57 300 100 0004",
                    "Parque Industrial, Barranquilla",
                    CompanyStatus.ACTIVE
            ),
            new CompanySeed(
                    HORIZONTE,
                    "Distribuidora Horizonte SA",
                    "900100005-5",
                    "contacto@horizonte.demo",
                    "+57 300 100 0005",
                    "Centro Comercial, Medellín",
                    CompanyStatus.INACTIVE
            )
    );

    public static final List<UserSeed> USERS = List.of(
            new UserSeed(AGRO, "Ana María Torres", "admin.agro@demo.local", UserRole.ADMIN, true),
            new UserSeed(AGRO, "Carlos Ruiz", "gerente.agro@demo.local", UserRole.MANAGER, true),
            new UserSeed(AGRO, "Lucía Gómez", "operador.agro@demo.local", UserRole.OPERATOR, true),
            new UserSeed(CARIBE, "Jorge Salcedo", "admin.caribe@demo.local", UserRole.ADMIN, true),
            new UserSeed(CARIBE, "Marina Pérez", "gerente.caribe@demo.local", UserRole.MANAGER, true),
            new UserSeed(CARIBE, "Andrés Rojas", "operador.caribe@demo.local", UserRole.OPERATOR, true),
            new UserSeed(LOGISTICA, "Sandra Mejía", "admin.logistica@demo.local", UserRole.ADMIN, true),
            new UserSeed(LOGISTICA, "Felipe Castro", "gerente.logistica@demo.local", UserRole.MANAGER, true),
            new UserSeed(LOGISTICA, "Diego Herrera", "operador.logistica@demo.local", UserRole.OPERATOR, true),
            new UserSeed(EMPAQUES, "Paula Rincón", "admin.empaques@demo.local", UserRole.ADMIN, true),
            new UserSeed(EMPAQUES, "Mateo Vargas", "gerente.empaques@demo.local", UserRole.MANAGER, true),
            new UserSeed(EMPAQUES, "Sofía Luna", "operador.empaques@demo.local", UserRole.OPERATOR, true),
            new UserSeed(HORIZONTE, "Ricardo Molina", "admin.horizonte@demo.local", UserRole.ADMIN, false)
    );

    public static final List<CategorySeed> CATEGORIES = List.of(
            new CategorySeed(AGRO, "Frutas Frescas", "Frutas cosechadas y listas para distribución", true),
            new CategorySeed(AGRO, "Hortalizas", "Hortalizas de hoja y de raíz", true),
            new CategorySeed(AGRO, "Granos", "Granos y productos de cosecha seca", true),
            new CategorySeed(CARIBE, "Tropicales", "Frutas tropicales de clima cálido", true),
            new CategorySeed(CARIBE, "Cítricos", "Cítricos y derivados", true),
            new CategorySeed(CARIBE, "Procesados", "Pulpas, jugos y productos transformados", true),
            new CategorySeed(LOGISTICA, "Insumos Logísticos", "Materiales para operación logística", true),
            new CategorySeed(LOGISTICA, "Embalaje", "Elementos de protección y rotulado", true),
            new CategorySeed(EMPAQUES, "Cartón", "Cajas y empaques de cartón", true),
            new CategorySeed(EMPAQUES, "Plástico", "Bolsas, film y tarimas plásticas", true),
            new CategorySeed(HORIZONTE, "Abarrotes", "Productos de consumo masivo", false)
    );

    public static final List<ProductSeed> PRODUCTS = List.of(
            new ProductSeed(AGRO, "Frutas Frescas", "MANZANA-001", "Manzana Roja",
                    "Manzana roja seleccionada", UnitOfMeasure.KG, true),
            new ProductSeed(AGRO, "Frutas Frescas", "PLATANO-001", "Plátano Maduro",
                    "Plátano maduro de primera calidad", UnitOfMeasure.KG, true),
            new ProductSeed(AGRO, "Hortalizas", "TOMATE-001", "Tomate Chonto",
                    "Tomate chonto fresco", UnitOfMeasure.KG, true),
            new ProductSeed(AGRO, "Granos", "CAFE-001", "Café Verde",
                    "Café verde pergamino", UnitOfMeasure.KG, true),
            new ProductSeed(AGRO, "Procesados", "PULPA-MANZANA-001", "Pulpa de Manzana",
                    "Pulpa de manzana pasteurizada", UnitOfMeasure.KG, true),
            new ProductSeed(CARIBE, "Tropicales", "MANGO-001", "Mango Tommy",
                    "Mango Tommy Atkins", UnitOfMeasure.KG, true),
            new ProductSeed(CARIBE, "Tropicales", "PAPAYA-001", "Papaya Hawaiana",
                    "Papaya hawaiana madura", UnitOfMeasure.KG, true),
            new ProductSeed(CARIBE, "Cítricos", "LIMON-001", "Limón Tahití",
                    "Limón Tahití fresco", UnitOfMeasure.KG, true),
            new ProductSeed(CARIBE, "Cítricos", "NARANJA-001", "Naranja Valencia",
                    "Naranja Valencia para jugo", UnitOfMeasure.KG, true),
            new ProductSeed(CARIBE, "Procesados", "JUGO-TROPICAL-001", "Jugo Tropical",
                    "Jugo de mango y papaya", UnitOfMeasure.L, true),
            new ProductSeed(LOGISTICA, "Insumos Logísticos", "CAJA-CARTON-001", "Caja de Cartón",
                    "Caja corrugada para despacho", UnitOfMeasure.UNIT, true),
            new ProductSeed(LOGISTICA, "Insumos Logísticos", "FILM-STRETCH-001", "Film Stretch",
                    "Film stretch para paletizado", UnitOfMeasure.KG, true),
            new ProductSeed(LOGISTICA, "Embalaje", "ETIQUETA-001", "Etiqueta Térmica",
                    "Etiqueta para trazabilidad", UnitOfMeasure.UNIT, true),
            new ProductSeed(EMPAQUES, "Cartón", "CAJA-CORRUGADA-001", "Caja Corrugada",
                    "Caja corrugada de alta resistencia", UnitOfMeasure.UNIT, true),
            new ProductSeed(EMPAQUES, "Plástico", "BOLSA-PLASTICO-001", "Bolsa Plástica",
                    "Bolsa plástica industrial", UnitOfMeasure.UNIT, true),
            new ProductSeed(EMPAQUES, "Plástico", "TARIMA-001", "Tarima Plástica",
                    "Tarima plástica reutilizable", UnitOfMeasure.UNIT, true),
            new ProductSeed(HORIZONTE, "Abarrotes", "PRODUCTO-MIXTO-001", "Producto Mixto",
                    "Producto de demostración para compañía inactiva", UnitOfMeasure.UNIT, false)
    );

    public static final List<ComponentSeed> COMPONENTS = List.of(
            new ComponentSeed(CARIBE, "JUGO-TROPICAL-001", "MANGO-001", new BigDecimal("2.0000")),
            new ComponentSeed(CARIBE, "JUGO-TROPICAL-001", "PAPAYA-001", new BigDecimal("1.0000")),
            new ComponentSeed(AGRO, "PULPA-MANZANA-001", "MANZANA-001", new BigDecimal("1.5000"))
    );

    public static final List<LotSeed> LOTS = List.of(
            new LotSeed(AGRO, "MANZANA-001", "AGRO-MAN-001", LotStatus.ACTIVE, LotQuality.PREMIUM,
                    new BigDecimal("500.0000"), 12, 25),
            new LotSeed(AGRO, "MANZANA-001", "AGRO-MAN-002", LotStatus.BLOCKED, LotQuality.STANDARD,
                    new BigDecimal("300.0000"), 18, 10),
            new LotSeed(AGRO, "TOMATE-001", "AGRO-TOM-001", LotStatus.ACTIVE, LotQuality.STANDARD,
                    new BigDecimal("200.0000"), 6, 9),
            new LotSeed(AGRO, "PLATANO-001", "AGRO-PLA-001", LotStatus.ACTIVE, LotQuality.STANDARD,
                    new BigDecimal("150.0000"), 7, 14),
            new LotSeed(AGRO, "CAFE-001", "AGRO-CAF-001", LotStatus.ACTIVE, LotQuality.PREMIUM,
                    new BigDecimal("100.0000"), 30, 120),
            new LotSeed(CARIBE, "MANGO-001", "CARIBE-MAN-001", LotStatus.ACTIVE, LotQuality.PREMIUM,
                    new BigDecimal("400.0000"), 9, 18),
            new LotSeed(CARIBE, "PAPAYA-001", "CARIBE-PAP-001", LotStatus.ACTIVE, LotQuality.STANDARD,
                    new BigDecimal("250.0000"), 5, 8),
            new LotSeed(CARIBE, "LIMON-001", "CARIBE-LIM-001", LotStatus.ACTIVE, LotQuality.STANDARD,
                    new BigDecimal("300.0000"), 8, 20),
            new LotSeed(CARIBE, "JUGO-TROPICAL-001", "CARIBE-JUG-001", LotStatus.ACTIVE, LotQuality.PREMIUM,
                    new BigDecimal("100.0000"), 3, 12),
            new LotSeed(CARIBE, "NARANJA-001", "CARIBE-NAR-001", LotStatus.RECALLED, LotQuality.ECONOMY,
                    new BigDecimal("200.0000"), 20, 5),
            new LotSeed(LOGISTICA, "CAJA-CARTON-001", "LOG-CAJ-001", LotStatus.ACTIVE, LotQuality.STANDARD,
                    new BigDecimal("1000.0000"), 22, 180),
            new LotSeed(LOGISTICA, "FILM-STRETCH-001", "LOG-FIL-001", LotStatus.ACTIVE, LotQuality.STANDARD,
                    new BigDecimal("500.0000"), 20, 150),
            new LotSeed(EMPAQUES, "CAJA-CORRUGADA-001", "EMP-CAJ-001", LotStatus.ACTIVE, LotQuality.PREMIUM,
                    new BigDecimal("2000.0000"), 16, 220),
            new LotSeed(EMPAQUES, "BOLSA-PLASTICO-001", "EMP-BOL-001", LotStatus.ACTIVE, LotQuality.STANDARD,
                    new BigDecimal("1500.0000"), 14, 200),
            new LotSeed(HORIZONTE, "PRODUCTO-MIXTO-001", "HOR-MIX-001", LotStatus.EXHAUSTED, LotQuality.ECONOMY,
                    BigDecimal.ZERO, 60, 2)
    );

    public static final List<BoxSeed> BOXES = List.of(
            new BoxSeed(AGRO, "CAJA-AGRO-001", BoxStatus.OPEN, List.of("AGRO-MAN-001", "AGRO-TOM-001")),
            new BoxSeed(AGRO, "CAJA-AGRO-002", BoxStatus.CLOSED, List.of("AGRO-PLA-001")),
            new BoxSeed(AGRO, "CAJA-AGRO-003", BoxStatus.OPEN, List.of("AGRO-CAF-001")),
            new BoxSeed(CARIBE, "CAJA-CARIBE-001", BoxStatus.OPEN, List.of("CARIBE-MAN-001", "CARIBE-LIM-001")),
            new BoxSeed(CARIBE, "CAJA-CARIBE-002", BoxStatus.OPEN, List.of("CARIBE-PAP-001")),
            new BoxSeed(LOGISTICA, "CAJA-LOG-001", BoxStatus.CLOSED, List.of("LOG-CAJ-001")),
            new BoxSeed(LOGISTICA, "CAJA-LOG-002", BoxStatus.OPEN, List.of("LOG-FIL-001")),
            new BoxSeed(EMPAQUES, "CAJA-EMP-001", BoxStatus.OPEN, List.of("EMP-CAJ-001", "EMP-BOL-001")),
            new BoxSeed(HORIZONTE, "CAJA-HOR-001", BoxStatus.DISSOLVED, List.of("HOR-MIX-001"))
    );

    public static final List<PalletSeed> PALLETS = List.of(
            new PalletSeed(AGRO, "PAL-AGRO-001", PalletStatus.OPEN, List.of("CAJA-AGRO-001", "CAJA-AGRO-002")),
            new PalletSeed(AGRO, "PAL-AGRO-002", PalletStatus.CLOSED, List.of("CAJA-AGRO-003")),
            new PalletSeed(CARIBE, "PAL-CARIBE-001", PalletStatus.OPEN, List.of("CAJA-CARIBE-001")),
            new PalletSeed(LOGISTICA, "PAL-LOG-001", PalletStatus.OPEN, List.of("CAJA-LOG-001", "CAJA-LOG-002")),
            new PalletSeed(EMPAQUES, "PAL-EMP-001", PalletStatus.OPEN, List.of("CAJA-EMP-001"))
    );

    public static final List<ShipmentSeed> SHIPMENTS = List.of(
            new ShipmentSeed("SHIP-AGRO-CARIBE-001", AGRO, CARIBE, null, "DRAFT",
                    "Borrador pendiente de despacho", 1,
                    List.of(new ShipmentItemSeed("AGRO-MAN-001", new BigDecimal("100.0000")),
                            new ShipmentItemSeed("AGRO-TOM-001", new BigDecimal("50.0000")))),
            new ShipmentSeed("SHIP-CARIBE-LOG-001", CARIBE, LOGISTICA, null, "DISPATCHED",
                    "Despacho pendiente de recepción en destino", 2,
                    List.of(new ShipmentItemSeed("CARIBE-MAN-001", new BigDecimal("80.0000")),
                            new ShipmentItemSeed("CARIBE-LIM-001", new BigDecimal("60.0000")))),
            new ShipmentSeed("SHIP-EMP-AGRO-001", EMPAQUES, AGRO, null, "PARTIALLY_RECEIVED",
                    "Recepción parcial de empaques", 4,
                    List.of(new ShipmentItemSeed("EMP-CAJ-001", new BigDecimal("400.0000")),
                            new ShipmentItemSeed("EMP-BOL-001", new BigDecimal("300.0000")))),
            new ShipmentSeed("SHIP-AGRO-LOG-001", AGRO, LOGISTICA, null, "RECEIVED",
                    "Entrega recibida completa", 7,
                    List.of(new ShipmentItemSeed("AGRO-PLA-001", new BigDecimal("60.0000")),
                            new ShipmentItemSeed("AGRO-CAF-001", new BigDecimal("20.0000")))),
            new ShipmentSeed("SHIP-CARIBE-EMP-001", CARIBE, EMPAQUES, null, "DISCREPANCY",
                    "Faltante detectado en la recepción final", 3,
                    List.of(new ShipmentItemSeed("CARIBE-PAP-001", new BigDecimal("100.0000")),
                            new ShipmentItemSeed("CARIBE-MAN-001", new BigDecimal("50.0000")))),
            new ShipmentSeed("SHIP-LOG-AGRO-001", LOGISTICA, AGRO, null, "CANCELLED",
                    "Envío cancelado antes del despacho", 5,
                    List.of(new ShipmentItemSeed("LOG-CAJ-001", new BigDecimal("100.0000"))))
    );
}
