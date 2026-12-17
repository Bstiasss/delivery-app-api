package com.deliveryapp.backend.common.data;

import com.deliveryapp.backend.order.enums.EOrderStatus;
import com.deliveryapp.backend.order.enums.EPaymentType;
import com.deliveryapp.backend.order.model.Order;
import com.deliveryapp.backend.order.model.OrderHistory;
import com.deliveryapp.backend.order.model.OrderHistoryItem;
import com.deliveryapp.backend.order.model.OrderItem;
import com.deliveryapp.backend.order.repository.OrderRepository;
import com.deliveryapp.backend.product.enums.EProductStatus;
import com.deliveryapp.backend.product.model.Product;
import com.deliveryapp.backend.product.repository.ProductRepository;
import com.deliveryapp.backend.review.model.Review;
import com.deliveryapp.backend.review.repository.ReviewRepository;
import com.deliveryapp.backend.store.model.Store;
import com.deliveryapp.backend.store.repository.StoreRepository;
import com.deliveryapp.backend.user.enums.ERole;
import com.deliveryapp.backend.user.model.User;
import com.deliveryapp.backend.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import com.deliveryapp.backend.order.service.OrderHistoryService;
import org.springframework.transaction.annotation.Transactional;
import com.deliveryapp.backend.user.model.DeliveryAddress;
import com.deliveryapp.backend.user.repository.DeliveryAddressRepository;
import com.deliveryapp.backend.store.repository.StoreCreationRequestRepository;
import com.deliveryapp.backend.complaint.repository.ComplaintRepository;
import com.deliveryapp.backend.user.repository.EmailVerificationTokenRepository;
import com.deliveryapp.backend.user.repository.PasswordResetTokenRepository;
import com.deliveryapp.backend.order.repository.OrderHistoryRepository;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final StoreRepository storeRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;
    private final OrderRepository orderRepository;
    private final ReviewRepository reviewRepository;
    private final OrderHistoryService orderHistoryService;
    private final DeliveryAddressRepository deliveryAddressRepository;
    private final StoreCreationRequestRepository storeCreationRequestRepository;
    private final ComplaintRepository complaintRepository;
    private final EmailVerificationTokenRepository emailVerificationTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final OrderHistoryRepository orderHistoryRepository;

    @Transactional
    @Override
    public void run(String... args) throws Exception {

        // Primero eliminamos los registros que dependen de OrderHistory
        reviewRepository.deleteAll();
        reviewRepository.flush();

        complaintRepository.deleteAll();
        complaintRepository.flush();

// Después eliminamos los historiales anteriores
        orderHistoryRepository.deleteAll();
        orderHistoryRepository.flush();

// Eliminamos solicitudes, tokens y direcciones
        storeCreationRequestRepository.deleteAll();
        storeCreationRequestRepository.flush();

        emailVerificationTokenRepository.deleteAll();
        emailVerificationTokenRepository.flush();

        passwordResetTokenRepository.deleteAll();
        passwordResetTokenRepository.flush();

        deliveryAddressRepository.deleteAll();
        deliveryAddressRepository.flush();

// Finalmente eliminamos los datos principales
        orderRepository.deleteAll();
        orderRepository.flush();

        productRepository.deleteAll();
        productRepository.flush();

        storeRepository.deleteAll();
        storeRepository.flush();

        userRepository.deleteAll();
        userRepository.flush();

        if (userRepository.count() == 0) {

            ////////////// Usuarios
            User lucas = userRepository.save(
                    User.builder()
                            .name("Lucas")
                            .lastName("Darth Vader")
                            .email("lucas@mail.com")
                            .password(passwordEncoder.encode("passDeLucas1"))
                            .role(ERole.ROLE_CONSUMER)
                            .emailVerified(true)
                            .build()
            );

            if (deliveryAddressRepository.countByUserId(lucas.getId()) == 0) {

                deliveryAddressRepository.saveAll(List.of(

                        DeliveryAddress.builder()
                                .address("Av. Colón 2450, Mar del Plata")
                                .latitude(BigDecimal.valueOf(-38.004430012815995))
                                .longitude(BigDecimal.valueOf(-57.54866496712585))
                                .isDefault(true)
                                .user(lucas)
                                .build(),

                        DeliveryAddress.builder()
                                .address("Güemes 2700, Mar del Plata")
                                .latitude(BigDecimal.valueOf(-38.013930879554806))
                                .longitude(BigDecimal.valueOf(-57.54015773185447))
                                .isDefault(false)
                                .user(lucas)
                                .build(),

                        DeliveryAddress.builder()
                                .address("Av. Argentina 255, Sierra de los Padres")
                                .latitude(BigDecimal.valueOf(-37.9446))
                                .longitude(BigDecimal.valueOf(-57.7808))
                                .isDefault(false)
                                .user(lucas)
                                .build()
                ));
            }

            User galo = userRepository.save(
                    User.builder()
                            .name("Galo")
                            .lastName("Skywalker")
                            .email("galo@mail.com")
                            .password(passwordEncoder.encode("passDeGalo1"))
                            .role(ERole.ROLE_MERCHANT)
                            .emailVerified(true)
                            .build()
            );

            User sofia = userRepository.save(
                    User.builder()
                            .name("Sofia")
                            .lastName("Leia")
                            .email("sofia@mail.com")
                            .password(passwordEncoder.encode("passDeSofia1"))
                            .role(ERole.ROLE_MERCHANT)
                            .emailVerified(true)
                            .build()
            );

            User tomas = userRepository.save(
                    User.builder()
                            .name("Tomas")
                            .lastName("Yoda")
                            .email("tomas@mail.com")
                            .password(passwordEncoder.encode("passDeTomas1"))
                            .role(ERole.ROLE_RIDER)
                            .emailVerified(true)
                            .build()
            );

            userRepository.save(
                    User.builder()
                            .name("Nico")
                            .lastName("Chewbacca")
                            .email("nico@mail.com")
                            .password(passwordEncoder.encode("passDeNico1"))
                            .role(ERole.ROLE_ADMINISTRATOR)
                            .emailVerified(true)
                            .build()
            );

            ////////////// Comercios
            Store galoHut = storeRepository.save(
                    Store.builder()
                            .name("Galo Hut")
                            .address("Moreno 2902 - MDP")
                            .owner(galo)
                            .latitude(BigDecimal.valueOf(-38.00014542929319))
                            .longitude(BigDecimal.valueOf(-57.551855545349795))
                            .build()
            );

            Store sushiZen = storeRepository.save(
                    Store.builder()
                            .name("Sushi Zen")
                            .address("Las Heras 2625 - MDP")
                            .owner(sofia)
                            .latitude(BigDecimal.valueOf(-38.011233156136946))
                            .longitude(BigDecimal.valueOf(-57.544055903019114))
                            .build()
            );

            Store galoBurger = storeRepository.save(
                    Store.builder()
                            .name("Galo Burger")
                            .address("Av. Argentina 310 - Sierra de los Padres")
                            .owner(galo)
                            .latitude(BigDecimal.valueOf(-37.9450))
                            .longitude(BigDecimal.valueOf(-57.7790))
                            .build()
            );

            ////////////// Productos de la Pizzería de Galo
            Product pizzaMuzzarella = productRepository.save(
                    Product.builder()
                            .name("Pizza Muzzarella")
                            .price(BigDecimal.valueOf(11000))
                            .description("Clásica salsa de tomate casera, abundante muzzarella derretida y orégano.")
                            .imageURL("/assets/productImgs/1/1.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(8)
                            .store(galoHut)
                            .build()
            );

            Product pizzaNapolitana = productRepository.save(
                    Product.builder()
                            .name("Pizza Napolitana")
                            .price(BigDecimal.valueOf(12500))
                            .description("Salsa de tomate, muzzarella, rodajas de tomate fresco, ajo y albahaca.")
                            .imageURL("/assets/productImgs/1/2.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(5)
                            .store(galoHut)
                            .build()
            );

            productRepository.save(
                    Product.builder()
                            .name("Pizza Fugazzeta")
                            .price(BigDecimal.valueOf(12000))
                            .description("Base crocante con abundante cebolla blanca caramelizada, muzzarella y orégano.")
                            .imageURL("/assets/productImgs/1/3.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(10)
                            .store(galoHut)
                            .build()
            );

            Product pizzaCalabresa = productRepository.save(
                    Product.builder()
                            .name("Pizza Calabresa")
                            .price(BigDecimal.valueOf(13500))
                            .description("Salsa de tomate, muzzarella fundida y rodajas de longaniza calabresa.")
                            .imageURL("/assets/productImgs/1/4.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(3)
                            .store(galoHut)
                            .build()
            );

            Product pizzaJamonMorrones = productRepository.save(
                    Product.builder()
                            .name("Pizza Jamón y Morrones")
                            .price(BigDecimal.valueOf(13200))
                            .description("Salsa de tomate, muzzarella, jamón cocido natural y morrones asados.")
                            .imageURL("/assets/productImgs/1/5.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(7)
                            .store(galoHut)
                            .build()
            );

            productRepository.save(
                    Product.builder()
                            .name("Pizza Cuatro Quesos")
                            .price(BigDecimal.valueOf(14500))
                            .description("Combinación intensa de muzzarella, roquefort, parmesano y queso provolone.")
                            .imageURL("/assets/productImgs/1/6.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(0)
                            .store(galoHut)
                            .build()
            );

            Product pizzaRuculaCrudo = productRepository.save(
                    Product.builder()
                            .name("Pizza Rúcula y Crudo")
                            .price(BigDecimal.valueOf(15200))
                            .description("Muzzarella, jamón crudo estacionado, hojas de rúcula fresca y parmesano.")
                            .imageURL("/assets/productImgs/1/7.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(4)
                            .store(galoHut)
                            .build()
            );

            Product pizzaFugazzetaRellena = productRepository.save(
                    Product.builder()
                            .name("Pizza Fugazzeta Rellena")
                            .price(BigDecimal.valueOf(16000))
                            .description("Doble masa rellena de muzzarella y jamón, cubierta con cebolla dorada.")
                            .imageURL("/assets/productImgs/1/8.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(2)
                            .store(galoHut)
                            .build()
            );

            Product pizzaPepperoni = productRepository.save(
                    Product.builder()
                            .name("Pizza Pepperoni")
                            .price(BigDecimal.valueOf(14000))
                            .description("Salsa de tomate, muzzarella y rodajas de pepperoni ligeramente picante.")
                            .imageURL("/assets/productImgs/1/9.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(9)
                            .store(galoHut)
                            .build()
            );

            productRepository.save(
                    Product.builder()
                            .name("Pizza Provolone")
                            .price(BigDecimal.valueOf(13800))
                            .description("Salsa de tomate, muzzarella y queso provolone gratinado con chimichurri.")
                            .imageURL("/assets/productImgs/1/10.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(6)
                            .store(galoHut)
                            .build()
            );

            productRepository.save(
                    Product.builder()
                            .name("Pizza Anchoas")
                            .price(BigDecimal.valueOf(12800))
                            .description("Salsa de tomate especiada, filetes de anchoas, alcaparras y aceitunas negras.")
                            .imageURL("/assets/productImgs/1/11.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(1)
                            .store(galoHut)
                            .build()
            );

            productRepository.save(
                    Product.builder()
                            .name("Pizza Champiñones")
                            .price(BigDecimal.valueOf(14200))
                            .description("Salsa de tomate, muzzarella, champiñones salteados al ajillo y perejil.")
                            .imageURL("/assets/productImgs/1/12.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(8)
                            .store(galoHut)
                            .build()
            );

            productRepository.save(
                    Product.builder()
                            .name("Pizza Roquefort y Apio")
                            .price(BigDecimal.valueOf(14400))
                            .description("Base de muzzarella con queso azul fundido, apio fresco picado y nueces.")
                            .imageURL("/assets/productImgs/1/13.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(5)
                            .store(galoHut)
                            .build()
            );

            productRepository.save(
                    Product.builder()
                            .name("Pizza Palmitos y Salsa Golf")
                            .price(BigDecimal.valueOf(14800))
                            .description("Muzzarella, jamón cocido, palmitos en rodajas, huevo duro y salsa golf.")
                            .imageURL("/assets/productImgs/1/14.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(3)
                            .store(galoHut)
                            .build()
            );

            productRepository.save(
                    Product.builder()
                            .name("Pizza Vegetariana")
                            .price(BigDecimal.valueOf(13400))
                            .description("Salsa de tomate, muzzarella, berenjenas, zucchini, cebolla y morrones.")
                            .imageURL("/assets/productImgs/1/15.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(7)
                            .store(galoHut)
                            .build()
            );

            ////////////// Productos de Sushi de Sofía
            Product nigiriSalmon = productRepository.save(
                    Product.builder()
                            .name("Nigiri de Salmón")
                            .price(BigDecimal.valueOf(25100))
                            .description("Finas láminas de salmón fresco sobre arroz avinagrado.")
                            .imageURL("/assets/productImgs/2/1.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(10)
                            .store(sushiZen)
                            .build()
            );

            Product rollPhiladelphia = productRepository.save(
                    Product.builder()
                            .name("Roll Philadelphia")
                            .price(BigDecimal.valueOf(23500))
                            .description("Relleno de salmón fresco, queso crema y palta, cubierto con sésamo.")
                            .imageURL("/assets/productImgs/2/2.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(6)
                            .store(sushiZen)
                            .build()
            );

            Product rollNewYork = productRepository.save(
                    Product.builder()
                            .name("Roll New York")
                            .price(BigDecimal.valueOf(22800))
                            .description("Salmón rosado, palta fresca y pepino envueltos en arroz y sésamo.")
                            .imageURL("/assets/productImgs/2/3.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(4)
                            .store(sushiZen)
                            .build()
            );

            Product rollCalifornia = productRepository.save(
                    Product.builder()
                            .name("Roll California")
                            .price(BigDecimal.valueOf(20500))
                            .description("Kanikama, palta y pepino con semillas de sésamo tostado por fuera.")
                            .imageURL("/assets/productImgs/2/4.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(9)
                            .store(sushiZen)
                            .build()
            );

            Product hotRollSalmon = productRepository.save(
                    Product.builder()
                            .name("Hot Roll de Salmón")
                            .price(BigDecimal.valueOf(24900))
                            .description("Roll rebozado en panko crocante, relleno de salmón y queso crema.")
                            .imageURL("/assets/productImgs/2/5.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(2)
                            .store(sushiZen)
                            .build()
            );

            productRepository.save(
                    Product.builder()
                            .name("Sashimi de Salmón")
                            .price(BigDecimal.valueOf(27500))
                            .description("Cortes frescos de salmón rosado premium servidos sin arroz.")
                            .imageURL("/assets/productImgs/2/6.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(0)
                            .store(sushiZen)
                            .build()
            );

            Product rollBuenosAires = productRepository.save(
                    Product.builder()
                            .name("Roll Buenos Aires")
                            .price(BigDecimal.valueOf(26200))
                            .description("Relleno de salmón, langostinos y queso, cubierto con láminas de salmón.")
                            .imageURL("/assets/productImgs/2/7.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(5)
                            .store(sushiZen)
                            .build()
            );

            productRepository.save(
                    Product.builder()
                            .name("Geishas de Salmón")
                            .price(BigDecimal.valueOf(25800))
                            .description("Bocados de queso crema y palta envueltos en láminas de salmón fresco.")
                            .imageURL("/assets/productImgs/2/8.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(7)
                            .store(sushiZen)
                            .build()
            );

            Product rollAcevichado = productRepository.save(
                    Product.builder()
                            .name("Roll Acevichado")
                            .price(BigDecimal.valueOf(26500))
                            .description("Langostinos empanizados y palta, bañado en salsa acevichada cítrica.")
                            .imageURL("/assets/productImgs/2/9.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(3)
                            .store(sushiZen)
                            .build()
            );

            productRepository.save(
                    Product.builder()
                            .name("Temaki de Langostinos")
                            .price(BigDecimal.valueOf(18900))
                            .description("Cono de alga nori relleno de arroz, langostinos furai, palta y queso.")
                            .imageURL("/assets/productImgs/2/10.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(8)
                            .store(sushiZen)
                            .build()
            );

            productRepository.save(
                    Product.builder()
                            .name("Roll Vegano")
                            .price(BigDecimal.valueOf(19500))
                            .description("Palta, pepino, zanahoria glaseada y tomates secos con sésamo.")
                            .imageURL("/assets/productImgs/2/11.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(4)
                            .store(sushiZen)
                            .build()
            );

            Product combinado30 = productRepository.save(
                    Product.builder()
                            .name("Combinado 30 Piezas")
                            .price(BigDecimal.valueOf(48000))
                            .description("Selección variada de rolls, nigiris y geishas de salmón fresco.")
                            .imageURL("/assets/productImgs/2/12.jpg")
                            .status(EProductStatus.AVAILABLE)
                            .stock(1)
                            .store(sushiZen)
                            .build()
            );

            ////////////// Productos de Galo Burger

            productRepository.save(
                    Product.builder()
                            .name("Hamburguesa Clásica")
                            .price(BigDecimal.valueOf(8500))
                            .description("Hamburguesa de carne vacuna, queso cheddar, lechuga, tomate y salsa especial.")
                            .status(EProductStatus.AVAILABLE)
                            .stock(15)
                            .store(galoBurger)
                            .build()
            );

            productRepository.save(
                    Product.builder()
                            .name("Hamburguesa Doble")
                            .price(BigDecimal.valueOf(11500))
                            .description("Doble medallón de carne vacuna, doble cheddar y salsa especial.")
                            .status(EProductStatus.AVAILABLE)
                            .stock(12)
                            .store(galoBurger)
                            .build()
            );

            productRepository.save(
                    Product.builder()
                            .name("Hamburguesa Bacon")
                            .price(BigDecimal.valueOf(10500))
                            .description("Hamburguesa de carne vacuna, cheddar, panceta crocante y salsa barbacoa.")
                            .status(EProductStatus.AVAILABLE)
                            .stock(10)
                            .store(galoBurger)
                            .build()
            );

            productRepository.save(
                    Product.builder()
                            .name("Hamburguesa Completa")
                            .price(BigDecimal.valueOf(12000))
                            .description("Hamburguesa de carne vacuna, cheddar, jamón, huevo, lechuga y tomate.")
                            .status(EProductStatus.AVAILABLE)
                            .stock(10)
                            .store(galoBurger)
                            .build()
            );

            productRepository.save(
                    Product.builder()
                            .name("Hamburguesa BBQ")
                            .price(BigDecimal.valueOf(11000))
                            .description("Hamburguesa de carne vacuna, cheddar, cebolla caramelizada y salsa barbacoa.")
                            .status(EProductStatus.AVAILABLE)
                            .stock(8)
                            .store(galoBurger)
                            .build()
            );

            productRepository.save(
                    Product.builder()
                            .name("Papas Fritas")
                            .price(BigDecimal.valueOf(4500))
                            .description("Porción de papas fritas clásicas con sal.")
                            .status(EProductStatus.AVAILABLE)
                            .stock(20)
                            .store(galoBurger)
                            .build()
            );

            productRepository.save(
                    Product.builder()
                            .name("Papas con Cheddar")
                            .price(BigDecimal.valueOf(6500))
                            .description("Porción de papas fritas con cheddar fundido y panceta crocante.")
                            .status(EProductStatus.AVAILABLE)
                            .stock(15)
                            .store(galoBurger)
                            .build()
            );

            productRepository.save(
                    Product.builder()
                            .name("Combo Doble")
                            .price(BigDecimal.valueOf(14500))
                            .description("Hamburguesa doble con cheddar, porción de papas fritas y bebida.")
                            .status(EProductStatus.AVAILABLE)
                            .stock(10)
                            .store(galoBurger)
                            .build()
            );

            ////////////// Pedidos y Reseñas de Galo Hut
            Order orderGalo1 = orderRepository.save(
                    Order.builder()
                            .consumer(lucas)
                            .rider(tomas)
                            .store(galoHut)
                            .customerAddress("Av. Colón 2450 - MDP")
                            .customerLatitude(BigDecimal.valueOf(-37.9970000))
                            .customerLongitude(BigDecimal.valueOf(-57.5500000))
                            .latitude(galoHut.getLatitude())
                            .longitude(galoHut.getLongitude())
                            .items(List.of(
                                    OrderItem.builder().product(pizzaFugazzetaRellena).quantity(1).unitPrice(pizzaFugazzetaRellena.getPrice()).build(),
                                    OrderItem.builder().product(pizzaMuzzarella).quantity(1).unitPrice(pizzaMuzzarella.getPrice()).build()
                            ))
                            .total(BigDecimal.valueOf(27000))
                            .status(EOrderStatus.COMPLETED)
                            .paymentType(EPaymentType.TRANSFERENCIA)
                            .build()
            );

            Order orderGalo2 = orderRepository.save(
                    Order.builder()
                            .consumer(lucas)
                            .rider(tomas)
                            .store(galoHut)
                            .customerAddress("Av. Colón 2450 - MDP")
                            .customerLatitude(BigDecimal.valueOf(-37.9970000))
                            .customerLongitude(BigDecimal.valueOf(-57.5500000))
                            .latitude(galoHut.getLatitude())
                            .longitude(galoHut.getLongitude())
                            .items(List.of(
                                    OrderItem.builder().product(pizzaCalabresa).quantity(1).unitPrice(pizzaCalabresa.getPrice()).build()
                            ))
                            .total(BigDecimal.valueOf(13500))
                            .status(EOrderStatus.COMPLETED)
                            .paymentType(EPaymentType.EFECTIVO)
                            .build()
            );

            Order orderGalo3 = orderRepository.save(
                    Order.builder()
                            .consumer(lucas)
                            .rider(tomas)
                            .store(galoHut)
                            .customerAddress("Av. Colón 2450 - MDP")
                            .customerLatitude(BigDecimal.valueOf(-37.9970000))
                            .customerLongitude(BigDecimal.valueOf(-57.5500000))
                            .latitude(galoHut.getLatitude())
                            .longitude(galoHut.getLongitude())
                            .items(List.of(
                                    OrderItem.builder().product(pizzaNapolitana).quantity(1).unitPrice(pizzaNapolitana.getPrice()).build(),
                                    OrderItem.builder().product(pizzaJamonMorrones).quantity(1).unitPrice(pizzaJamonMorrones.getPrice()).build()
                            ))
                            .total(BigDecimal.valueOf(25700))
                            .status(EOrderStatus.COMPLETED)
                            .paymentType(EPaymentType.TRANSFERENCIA)
                            .build()
            );

            Order orderGalo4 = orderRepository.save(
                    Order.builder()
                            .consumer(lucas)
                            .rider(tomas)
                            .store(galoHut)
                            .customerAddress("Av. Colón 2450 - MDP")
                            .customerLatitude(BigDecimal.valueOf(-37.9970000))
                            .customerLongitude(BigDecimal.valueOf(-57.5500000))
                            .latitude(galoHut.getLatitude())
                            .longitude(galoHut.getLongitude())
                            .items(List.of(
                                    OrderItem.builder().product(pizzaRuculaCrudo).quantity(1).unitPrice(pizzaRuculaCrudo.getPrice()).build()
                            ))
                            .total(BigDecimal.valueOf(15200))
                            .status(EOrderStatus.COMPLETED)
                            .paymentType(EPaymentType.EFECTIVO)
                            .build()
            );

            orderRepository.save(
                    Order.builder()
                            .consumer(lucas)
                            .rider(tomas)
                            .store(galoHut)
                            .customerAddress("Av. Colón 2450 - MDP")
                            .customerLatitude(BigDecimal.valueOf(-37.9970000))
                            .customerLongitude(BigDecimal.valueOf(-57.5500000))
                            .latitude(galoHut.getLatitude())
                            .longitude(galoHut.getLongitude())
                            .items(List.of(
                                    OrderItem.builder().product(pizzaPepperoni).quantity(1).unitPrice(pizzaPepperoni.getPrice()).build()
                            ))
                            .total(pizzaPepperoni.getPrice())
                            .status(EOrderStatus.COMPLETED)
                            .paymentType(EPaymentType.TRANSFERENCIA)
                            .build()
            );

            ////////////// Pedidos y Reseñas de Sushi Zen
            Order orderSushi1 = orderRepository.save(
                    Order.builder()
                            .consumer(lucas)
                            .rider(tomas)
                            .store(sushiZen)
                            .customerAddress("Av. Colón 2450 - MDP")
                            .customerLatitude(BigDecimal.valueOf(-37.9970000))
                            .customerLongitude(BigDecimal.valueOf(-57.5500000))
                            .latitude(sushiZen.getLatitude())
                            .longitude(sushiZen.getLongitude())
                            .items(List.of(
                                    OrderItem.builder().product(combinado30).quantity(1).unitPrice(combinado30.getPrice()).build()
                            ))
                            .total(combinado30.getPrice())
                            .status(EOrderStatus.COMPLETED)
                            .paymentType(EPaymentType.TRANSFERENCIA)
                            .build()
            );

            Order orderSushi2 = orderRepository.save(
                    Order.builder()
                            .consumer(lucas)
                            .rider(tomas)
                            .store(sushiZen)
                            .customerAddress("Av. Colón 2450 - MDP")
                            .customerLatitude(BigDecimal.valueOf(-37.9970000))
                            .customerLongitude(BigDecimal.valueOf(-57.5500000))
                            .latitude(sushiZen.getLatitude())
                            .longitude(sushiZen.getLongitude())
                            .items(List.of(
                                    OrderItem.builder().product(rollAcevichado).quantity(1).unitPrice(rollAcevichado.getPrice()).build(),
                                    OrderItem.builder().product(nigiriSalmon).quantity(1).unitPrice(nigiriSalmon.getPrice()).build()
                            ))
                            .total(BigDecimal.valueOf(51600))
                            .status(EOrderStatus.COMPLETED)
                            .paymentType(EPaymentType.TRANSFERENCIA)
                            .build()
            );

            Order orderSushi3 = orderRepository.save(
                    Order.builder()
                            .consumer(lucas)
                            .rider(tomas)
                            .store(sushiZen)
                            .customerAddress("Av. Colón 2450 - MDP")
                            .customerLatitude(BigDecimal.valueOf(-37.9970000))
                            .customerLongitude(BigDecimal.valueOf(-57.5500000))
                            .latitude(sushiZen.getLatitude())
                            .longitude(sushiZen.getLongitude())
                            .items(List.of(
                                    OrderItem.builder().product(rollPhiladelphia).quantity(1).unitPrice(rollPhiladelphia.getPrice()).build(),
                                    OrderItem.builder().product(hotRollSalmon).quantity(1).unitPrice(hotRollSalmon.getPrice()).build()
                            ))
                            .total(BigDecimal.valueOf(48400))
                            .status(EOrderStatus.COMPLETED)
                            .paymentType(EPaymentType.EFECTIVO)
                            .build()
            );

            Order orderSushi4 = orderRepository.save(
                    Order.builder()
                            .consumer(lucas)
                            .rider(tomas)
                            .store(sushiZen)
                            .customerAddress("Av. Colón 2450 - MDP")
                            .customerLatitude(BigDecimal.valueOf(-37.9970000))
                            .customerLongitude(BigDecimal.valueOf(-57.5500000))
                            .latitude(sushiZen.getLatitude())
                            .longitude(sushiZen.getLongitude())
                            .items(List.of(
                                    OrderItem.builder().product(rollCalifornia).quantity(1).unitPrice(rollCalifornia.getPrice()).build(),
                                    OrderItem.builder().product(rollNewYork).quantity(1).unitPrice(rollNewYork.getPrice()).build()
                            ))
                            .total(BigDecimal.valueOf(43300))
                            .status(EOrderStatus.COMPLETED)
                            .paymentType(EPaymentType.EFECTIVO)
                            .build()
            );

            // Pedido completado de Sushi Zen SIN reseña (para probar el botón "Dejar reseña")
            orderRepository.save(
                    Order.builder()
                            .consumer(lucas)
                            .rider(tomas)
                            .store(sushiZen)
                            .customerAddress("Av. Colón 2450 - MDP")
                            .customerLatitude(BigDecimal.valueOf(-37.9970000))
                            .customerLongitude(BigDecimal.valueOf(-57.5500000))
                            .latitude(sushiZen.getLatitude())
                            .longitude(sushiZen.getLongitude())
                            .items(List.of(
                                    OrderItem.builder().product(rollBuenosAires).quantity(1).unitPrice(rollBuenosAires.getPrice()).build()
                            ))
                            .total(rollBuenosAires.getPrice())
                            .status(EOrderStatus.COMPLETED)
                            .paymentType(EPaymentType.EFECTIVO)
                            .build()
            );

            List<SeedReview> seedReviews = List.of(

                    // Reseñas de Galo Hut
                    new SeedReview(
                            orderGalo1.getId(),
                            5,
                            "¡Espectacular la Fugazzeta Rellena! Llegó súper caliente y con muchísimo queso. Sin dudas vuelvo a pedir."
                    ),

                    new SeedReview(
                            orderGalo2.getId(),
                            4,
                            "Muy buena la masa y el sabor de la Calabresa. Tardó unos minutitos más de lo esperado pero valió la pena."
                    ),

                    new SeedReview(
                            orderGalo3.getId(),
                            3,
                            "La Napolitana estaba rica, pero llegó un poco tibia y con poco ajo. Zafa, aunque esperaba un poco más."
                    ),

                    new SeedReview(
                            orderGalo4.getId(),
                            2,
                            "Vino bastante cargada de sal y con la masa un poco blanda en el centro. Una lástima."
                    ),

                    // Reseñas de Sushi Zen
                    new SeedReview(
                            orderSushi1.getId(),
                            5,
                            "El mejor sushi de Mar del Plata. El Combinado de 30 piezas súper fresco y con excelente presentación."
                    ),

                    new SeedReview(
                            orderSushi2.getId(),
                            5,
                            "Increíbles el Roll Acevichado y los Nigiris, se nota que el salmón es del día. Llegó impecable."
                    ),

                    new SeedReview(
                            orderSushi3.getId(),
                            3,
                            "El Philadelphia estaba bien, pero el Hot Roll perdió bastante lo crocante en el viaje. Bien de sabor pero mejorable."
                    ),

                    new SeedReview(
                            orderSushi4.getId(),
                            2,
                            "Me pareció un poco chico el tamaño de las piezas para lo que sale, y faltó salsa de soja extra."
                    )
            );

            List<Order> terminalOrders = orderRepository.findAll()
                    .stream()
                    .filter(order ->
                            order.getStatus() == EOrderStatus.COMPLETED ||
                                    order.getStatus() == EOrderStatus.CANCELLED
                    )
                    .toList();

            // Archivamos los pedidos finalizados y eliminamos los originales
            for (Order order : terminalOrders) {

                orderHistoryService.archiveOrder(order);

                orderRepository.delete(order);
            }

            // Creamos las reseñas asociadas a sus respectivos historiales
            for (SeedReview seedReview : seedReviews) {

                OrderHistory history = orderHistoryService
                        .findByOriginalOrderId(seedReview.orderId())
                        .orElseThrow(() -> new IllegalStateException(
                                "No se encontró el historial del pedido " + seedReview.orderId()
                        ));

                String consumerFullName =
                        history.getConsumerName() + " " +
                                history.getConsumerLastName();

                Review review = Review.builder()
                        .orderHistory(history)
                        .orderId(history.getOriginalOrderId())
                        .storeId(history.getStoreId())
                        .storeName(history.getStoreName())
                        .consumerId(history.getConsumerId())
                        .consumerName(consumerFullName.trim())
                        .rating(seedReview.rating())
                        .comment(seedReview.comment())
                        .items(history.getItems())
                        .build();

                reviewRepository.save(review);
            }

            System.out.println("Datos de prueba cargados");
        }
    }

    private record SeedReview(
            Long orderId,
            Integer rating,
            String comment
    ) {
    }
}