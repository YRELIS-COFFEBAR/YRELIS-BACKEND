package com.yrelis.coffeebar.service;

import java.math.BigDecimal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.yrelis.coffeebar.entity.Category;
import com.yrelis.coffeebar.entity.Product;
import com.yrelis.coffeebar.repository.CategoryRepository;
import com.yrelis.coffeebar.repository.ProductRepository;

/**
 * Siembra el menú de Yrelis CoffeeBar (categorías y productos) la primera vez que
 * arranca la aplicación. La fuente de verdad es el catálogo del frontend Angular.
 */
@Component
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final boolean enabled;

    public DataSeeder(
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            @Value("${app.seed.enabled:true}") boolean enabled) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.enabled = enabled;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!enabled) {
            log.info("Seeding del menú deshabilitado (app.seed.enabled=false).");
            return;
        }
        if (categoryRepository.count() > 0) {
            log.info("El menú ya existe ({} categorías). Se omite el seeding.", categoryRepository.count());
            return;
        }

        addCategory("almuerzos", "Almuerzo Confortable", "assets/images/products/lomo-saltado.jpg");
        addCategory("piqueo", "Piqueo", "assets/images/products/tequenos.jpg");
        addCategory("desayunos", "Desayunos", "assets/images/products/desayuno-americano.jpg");
        addCategory("jugos", "Jugos Naturales", "assets/images/products/jugos.jpg");
        addCategory("antojitos", "Antojitos", "assets/images/products/hamburguesa.jpg");
        addCategory("dulces", "Dulces", "assets/images/products/pancakes.jpg");
        addCategory("infusiones", "Infusiones Calientes", "assets/images/products/infusiones.jpg");
        addCategory("cafes", "Cafés", "assets/images/products/cafes.jpg");
        addCategory("frappes", "Frappés", "assets/images/products/frappes.jpg");
        addCategory("refrescantes", "Refrescantes", "assets/images/products/limonada.jpg");
        addCategory("icecoffee", "Ice Coffee", "assets/images/products/ice-coffee.jpg");
        addCategory("cervezas", "Cervezas y Gaseosas", "assets/images/products/cervezas.jpg");
        addCategory("bebidas-hot", "Bebidas Hot", "assets/images/products/calientitos.jpg");
        addCategory("happy-hour", "Happy Hour", "assets/images/products/cocteles.jpg");
        addCategory("shots", "Shots", "assets/images/products/shots.jpg");
        addCategory("cocteles-clasicos", "Coctelería Clásica", "assets/images/products/cocteles.jpg");
        addCategory("cocteles-cafe", "Coctelería Café", "assets/images/products/cocteles.jpg");
        addCategory("tendencia", "Cocteles de Tendencia", "assets/images/products/cocteles.jpg");

        // ---- Almuerzo Confortable ----
        product("fetuccini-huancaina-pollo", "Fetuccini a la Huancaina", "Con chuleta o pechuga de pollo.", 22, "almuerzos", null, null);
        product("fetuccini-huancaina-carne", "Fetuccini a la Huancaina", "Con lomo saltado, churrasco o bisteck.", 28, "almuerzos", null, null);
        product("fetuccini-pesto-pollo", "Fetuccini al Pesto", "Con chuleta o pechuga de pollo.", 22, "almuerzos", null, null);
        product("fetuccini-pesto-carne", "Fetuccini al Pesto", "Con lomo saltado, churrasco o bisteck.", 20, "almuerzos", null, null);
        product("fetuccini-alfredo", "Fetuccini a lo Alfredo", "Salsa bechamel - jamón, crema de leche, parmesano.", 20, "almuerzos", null, null);
        product("arroz-chaufa-carne", "Arroz Chaufa", "Carne.", 25, "almuerzos", null, null);
        product("arroz-chaufa-pollo", "Arroz Chaufa", "Pollo.", 20, "almuerzos", null, null);
        product("lomo-saltado", "Lomo Saltado", "Con arroz y papas fritas.", 28, "almuerzos", "Popular", null);
        product("pollo-saltado", "Pollo Saltado", "Con arroz y papas fritas.", 25, "almuerzos", null, null);
        product("cordon-blue", "Cordón Blue", "Con arroz, papa dorada en salsa de champiñones.", 25, "almuerzos", null, null);
        product("bisteck-pobre", "Bisteck a lo Pobre", "Con arroz, papas fritas, plátano y huevo.", 28, "almuerzos", null, null);
        product("pollo-plancha", "Pollo a la Plancha al Grill", "Elige 2 guarniciones: ensalada cocida, ensalada fresca, arroz o papa coctel.", 20, "almuerzos", null, null);

        // ---- Piqueo ----
        product("tequenos", "Tequeños de Queso", "Rellenos con queso + salsa de guacamole.", 18, "piqueo", null, null);
        product("chicharron-pollo", "Chicharrón de Pollo", "Marinados en salsa de casa + papas fritas y ensalada mixta.", 22, "piqueo", null, null);
        product("salchipapa-yrelis", "Salchipapa Yreli's", "Papas fritas, chorizo, hotdog, pollo deshilachado, huevo frito, salsa de la casa.", 22, "piqueo", "Favorito", null);
        product("alitas-bbq", "Alitas a la BBQ", "Aderezo casero, bañadas en salsa acevichada (limón, apio, culantro, ajo, kion) + papas fritas.", 22, "piqueo", null, null);

        // ---- Desayunos ----
        product("desayuno-americano", "Desayuno Americano", "Huevos revueltos, tostadas, café o jugo.", 18, "desayunos", null, null);
        product("desayuno-continental", "Desayuno Continental", "Tostadas, huevo, tocino y panqueque.", 20, "desayunos", null, null);
        product("desayuno-yrelis", "Desayuno Yreli's", "Tostadas, plátano, fresa, palta, huevo, café o jugo.", 18, "desayunos", null, null);
        product("omelette-leche", "Omelette + Leche", "Clásico (huevo-jamón) · Espinaca · Champiñones (huevo-champiñones-jamón).", 18, "desayunos", null, null);

        // ---- Jugos ----
        product("jugo-papaya", "Jugo de Papaya", "Preparado al momento.", 7, "jugos", null, null);
        product("jugo-pina", "Jugo de Piña", "Preparado al momento.", 7, "jugos", null, null);
        product("jugo-fresa", "Jugo de Fresa", "Preparado al momento.", 8, "jugos", null, null);
        product("jugo-mango", "Jugo de Mango", "Preparado al momento.", 10, "jugos", null, null);
        product("jugo-naranja", "Jugo de Naranja", "Preparado al momento.", 10, "jugos", null, null);
        product("jugo-surtido", "Jugo Surtido", "Preparado al momento.", 10, "jugos", null, null);
        product("jugo-maracumango", "Maracumango", "Maracuyá y mango.", 10, "jugos", null, null);
        product("jugo-especial", "Jugo Especial", "La combinación de la casa.", 12, "jugos", null, null);

        // ---- Antojitos ----
        product("sandwich-mixto", "Sandwich Mixto", "Pan de molde, jamón y queso edam.", 10, "antojitos", null, null);
        product("triples", "Triples", "Clásico: pollo, durazno y palta.", 10, "antojitos", null, null);
        product("croissants", "Croissants", "Mixto (jamón-queso) o pollo (pollo, apio, pecanas, mayonesa).", 10, "antojitos", null, null);
        product("hamburguesa-carne", "Hamburguesa", "Carne, lechuga, tomate y cremas.", 14, "antojitos", null, "Agregar huevo o queso|2");
        product("hamburguesa-pollo", "Hamburguesa", "Pollo, lechuga, tomate y cremas.", 14, "antojitos", null, "Agregar huevo o queso|2");
        product("empanada", "Empanada", "Carne y pollo.", 6, "antojitos", null, null);
        product("causa-rellena", "Causa Rellena", "Pollo o atún.", 15, "antojitos", null, null);
        product("choripan", "Choripán", "Chorizo a la parrilla en pan.", 10, "antojitos", null, null);

        // ---- Dulces ----
        product("keke-platano", "Keke de Plátano", "Horneado en casa.", 6, "dulces", null, null);
        product("keke-naranja", "Keke de Naranja", "Horneado en casa.", 6, "dulces", null, null);
        product("pancakes-arandanos", "Pancakes con Arándanos", "Esponjosos, con arándanos frescos.", 12, "dulces", "Nuevo", null);

        // ---- Infusiones ----
        product("manzanilla-anis", "Manzanilla / Anís", "Infusión caliente.", 3, "infusiones", null, null);
        product("hierba-luisa", "Hierba Luisa", "Infusión caliente.", 3, "infusiones", null, null);
        product("te-negro-muna", "Té Negro / Muña", "Infusión caliente.", 3, "infusiones", null, null);
        product("te-verde", "Té Verde", "Infusión caliente.", 3, "infusiones", null, null);
        product("infusiones-miel", "Infusiones con Miel", "Cualquier infusión con miel natural.", 10, "infusiones", null, null);

        // ---- Cafés ----
        product("espresso", "Espresso", "Café puro intenso.", 3, "cafes", null, null);
        product("americano", "Americano", "Espresso + agua caliente.", 7, "cafes", null, null);
        product("espresso-doble", "Espresso Doble", "Doble shot de café.", 8, "cafes", null, null);
        product("capuccino", "Capuccino", "Espresso, leche vaporizada y espuma.", 8, "cafes", null, null);
        product("latte", "Latte", "Espresso con abundante leche.", 9, "cafes", null, null);
        product("mocaccino", "Mocaccino", "Espresso, chocolate y leche.", 11, "cafes", null, null);
        product("chocolate-clasico", "Chocolate", "Chocolate caliente.", 10, "cafes", null, null);
        product("chocolate-menta", "Chocolate", "Chocolate caliente con naranja y menta.", 12, "cafes", null, null);

        // ---- Frappés ----
        product("frappe-mocca", "Frappé Mocca", "Café, chocolate y hielo.", 13, "frappes", null, null);
        product("frappe-algarrobina", "Frappé Algarrobina", "Sabor tradicional con algarrobina.", 13, "frappes", null, null);
        product("frappe-nutella", "Frappé Nutella", "Con crema de avellanas.", 15, "frappes", null, null);
        product("frappe-clasica", "Frappé Clásico", "El favorito de la casa.", 13, "frappes", null, null);
        product("frappe-oreo", "Frappé Oreo", "Con galletas Oreo.", 15, "frappes", null, null);

        // ---- Refrescantes ----
        product("limonada-vaso", "Limonada Clásica", "Limón recién exprimido.", 8, "refrescantes", null, null).setUnit("Vaso");
        product("limonada-jarra", "Limonada Clásica", "Limón recién exprimido. Para compartir.", 15, "refrescantes", null, null).setUnit("Jarra");
        product("frutos-rojos-vaso", "Frutos Rojos", "Mezcla de frutos rojos naturales.", 10, "refrescantes", null, null).setUnit("Vaso");
        product("frutos-rojos-jarra", "Frutos Rojos", "Mezcla de frutos rojos naturales. Para compartir.", 19, "refrescantes", null, null).setUnit("Jarra");
        product("jamaica-maracuya-vaso", "Jamaica con Maracuyá", "Flor de jamaica y maracuyá.", 10, "refrescantes", null, null).setUnit("Vaso");
        product("jamaica-maracuya-jarra", "Jamaica con Maracuyá", "Flor de jamaica y maracuyá. Para compartir.", 19, "refrescantes", null, null).setUnit("Jarra");
        product("limonada-fresa-vaso", "Limonada Fresa o Arándano", "Limón con fresa o arándano.", 9, "refrescantes", null, null).setUnit("Vaso");
        product("limonada-fresa-jarra", "Limonada Fresa o Arándano", "Limón con fresa o arándano. Para compartir.", 17, "refrescantes", null, null).setUnit("Jarra");
        product("maracuya-clasica-vaso", "Maracuyá Clásica", "Maracuyá natural.", 9, "refrescantes", null, null).setUnit("Vaso");
        product("maracuya-clasica-jarra", "Maracuyá Clásica", "Maracuyá natural. Para compartir.", 18, "refrescantes", null, null).setUnit("Jarra");
        product("maracuya-frozen-vaso", "Maracuyá Frozen", "Maracuyá con hielo frappé.", 11, "refrescantes", null, null).setUnit("Vaso");
        product("maracuya-frozen-jarra", "Maracuyá Frozen", "Maracuyá con hielo frappé. Para compartir.", 20, "refrescantes", null, null).setUnit("Jarra");
        product("sparkling-fresa-vaso", "Sparkling Fresa / Maracuyá", "Frutas naturales, hierba buena, limón y gaseosa blanca.", 8, "refrescantes", null, null).setUnit("Vaso");
        product("sparkling-fresa-jarra", "Sparkling Fresa / Maracuyá", "Frutas naturales, hierba buena, limón y gaseosa blanca. Para compartir.", 15, "refrescantes", null, null).setUnit("Jarra");

        // ---- Ice Coffee ----
        product("ice-caramel", "Ice Caramel", "Café helado con caramelo.", 14, "icecoffee", null, null);
        product("ice-mocca", "Ice Mocca", "Café helado con chocolate.", 14, "icecoffee", null, null);
        product("ice-capuccino", "Ice Capuccino", "Capuccino helado.", 12, "icecoffee", null, null);
        product("ice-americano", "Ice Americano", "Americano helado.", 10, "icecoffee", null, null);
        product("ice-latte", "Ice Latte", "Latte helado.", 12, "icecoffee", null, null);
        product("ice-matcha", "Ice Matcha", "Té matcha helado.", 14, "icecoffee", null, null);
        product("ice-latte-vainilla", "Ice Latte Vainilla", "Latte helado con vainilla.", 13, "icecoffee", null, null);

        // ---- Cervezas y Gaseosas ----
        product("pilsen", "Pilsen", "Cerveza clásica.", 7, "cervezas", null, null);
        product("corona", "Corona", "Cerveza mexicana.", 10, "cervezas", null, null);
        product("heineken", "Heineken", "Cerveza importada.", 10, "cervezas", null, null);
        product("cusquena", "Cusqueña", "Cerveza cusqueña.", 10, "cervezas", null, null);
        product("coca-cola", "Coca Cola", "Gaseosa 500 ml.", 3, "cervezas", null, null);
        product("inca-kola", "Inca Kola", "Gaseosa 500 ml.", 3, "cervezas", null, null);
        product("sprite", "Sprite", "Gaseosa 500 ml.", 3, "cervezas", null, null);

        // ---- Bebidas Hot ----
        product("calientito-1", "Calientito #1", "Naranja + té negro.", 17, "bebidas-hot", null, null);
        product("calientito-2", "Calientito #2", "Maracuyá y muña.", 17, "bebidas-hot", null, null);
        product("calientito-3", "Calientito #3", "Jengibre, limón y té negro.", 17, "bebidas-hot", null, null);

        // ---- Happy Hour ----
        product("happy-hour-semana", "Happy Hour", "Lunes a jueves · Solo cocteles clásicos.", 30, "happy-hour", "2x1", null).setUnit("Tábano");
        product("happy-hour-fin", "Happy Hour", "Viernes y sábado · Solo cocteles clásicos.", 35, "happy-hour", "2x1", null).setUnit("Tábano");

        // ---- Shots ----
        product("shot-tequila", "Shot de Tequila", "Servido con sal y limón.", 15, "shots", null, null);
        product("shot-pisco", "Shot de Pisco", "Pisco puro.", 15, "shots", null, null);

        // ---- Coctelería Clásica ----
        product("pisco-sour", "Pisco Sour", "Maracuyá · fresa · clásica.", 20, "cocteles-clasicos", null, null);
        product("mojitos", "Mojitos", "Frutos rojos · maracuyá · clásica.", 20, "cocteles-clasicos", null, null);
        product("chilcanos", "Chilcanos", "Maracuyá · hierba luisa · clásica.", 20, "cocteles-clasicos", null, null);
        product("tequila-sunrise", "Tequila Sunrise", "Tequila, naranja y granadina.", 25, "cocteles-clasicos", null, null);
        product("pina-colada", "Piña Colada", "Piña, coco y ron.", 25, "cocteles-clasicos", null, null);
        product("daiquiri", "Daiquiri", "Fresa · mango · durazno.", 20, "cocteles-clasicos", null, null);

        // ---- Coctelería Café ----
        product("espresso-martini", "Espresso Martini", "Espresso y vodka.", 22, "cocteles-cafe", null, null);
        product("coffee-tonic", "Coffee Tonic", "Café y tónica.", 20, "cocteles-cafe", null, null);
        product("coffee-sour", "Coffee Sour", "Café ácido con toques cítricos.", 18, "cocteles-cafe", null, null);
        product("irish-coffee", "Irish Coffee", "Café, whiskey e irlandesa.", 17, "cocteles-cafe", null, null);

        // ---- Cocteles de Tendencia ----
        product("machu-picchu", "Machu Picchu", "Coctel de autor.", 28, "tendencia", null, null);
        product("sacsayhuaman", "Sacsayhuaman", "Coctel de autor.", 28, "tendencia", null, null);
        product("aperol-spritz", "Aperol Spritz", "Aperol, prosecco y soda.", 30, "tendencia", null, null);
        product("blue-hawaii", "Blue Hawaii", "Coctel tropical azul.", 28, "tendencia", null, null);

        log.info("Menú sembrado: {} categorías y {} productos.",
                categoryRepository.count(), productRepository.count());
    }

    private void addCategory(String code, String name, String image) {
        Category category = new Category();
        category.setCode(code);
        category.setName(name);
        category.setImageUrl(image);
        categoryRepository.save(category);
    }

    private Product product(
            String code, String name, String description, double price,
            String categoryCode, String badge, String addonSpec) {
        Product product = new Product();
        product.setCode(code);
        product.setName(name);
        product.setDescription(description);
        product.setPrice(BigDecimal.valueOf(price));
        product.setBadge(badge);
        product.setCategory(categoryRepository.findByCode(categoryCode));
        product.setImageUrl("assets/images/products/" + code + ".jpg");
        if (addonSpec != null) {
            String[] parts = addonSpec.split("\\|");
            product.setAddonLabel(parts[0]);
            product.setAddonPrice(BigDecimal.valueOf(Double.parseDouble(parts[1])));
        }
        return productRepository.save(product);
    }
}
