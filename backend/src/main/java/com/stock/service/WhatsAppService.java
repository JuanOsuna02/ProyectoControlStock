package com.stock.service;

import com.stock.model.ItemPedido;
import com.stock.model.Pedido;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * ============================================
 * SERVICIO DE WHATSAPP (TWILIO)
 * ============================================
 * 
 * Este servicio envía mensajes por WhatsApp usando Twilio.
 * 
 * ¿QUÉ ES TWILIO?
 * Es un servicio que te permite:
 * - Enviar SMS
 * - Enviar WhatsApp
 * - Hacer llamadas telefónicas
 * - Todo desde código
 * 
 * PASOS PARA CONFIGURAR TWILIO:
 * 
 * 1. Crear cuenta gratis:
 *    https://www.twilio.com/try-twilio
 * 
 * 2. Obtener credenciales (Dashboard de Twilio):
 *    - Account SID: Es como tu "usuario"
 *    - Auth Token: Es como tu "contraseña"
 * 
 * 3. Activar WhatsApp Sandbox:
 *    - Ve a: Messaging > Try it out > Send a WhatsApp message
 *    - Seguí las instrucciones para conectar tu número
 *    - Te dan un número de Twilio para enviar mensajes
 * 
 * 4. Configurar en application.properties:
 *    twilio.account.sid=ACxxxxxxxxxxxxxx
 *    twilio.auth.token=xxxxxxxxxxxxxxxxxx
 *    twilio.whatsapp.from=whatsapp:+14155238886
 *    twilio.whatsapp.to=whatsapp:+5491123456789
 * 
 * IMPORTANTE - SANDBOX (MODO PRUEBA):
 * - Solo podés enviar a números que se hayan "unido" al sandbox
 * - Para producción, necesitás aprobar tu cuenta con WhatsApp Business API
 */
@Service
public class WhatsAppService {

    /**
     * @Value: Lee valores del archivo application.properties
     * 
     * Ejemplo:
     * Si en application.properties tenés:
     *   twilio.account.sid=AC123456
     * 
     * Entonces accountSid = "AC123456"
     */
    @Value("${twilio.account.sid}")
    private String accountSid;

    @Value("${twilio.auth.token}")
    private String authToken;

    @Value("${twilio.whatsapp.from}")
    private String fromNumber;

    @Value("${twilio.whatsapp.to}")
    private String toNumber;

    // Flag para saber si Twilio está configurado
    private boolean twilioConfigurado = false;

    /**
     * @PostConstruct: Se ejecuta después de crear el servicio
     * 
     * Inicializa Twilio con las credenciales.
     */
    @PostConstruct
    public void inicializarTwilio() {
        // Verificar que las credenciales estén configuradas
        if (accountSid != null && 
            !accountSid.equals("TU_ACCOUNT_SID_AQUI") && 
            !accountSid.isEmpty()) {
            
            try {
                Twilio.init(accountSid, authToken);
                twilioConfigurado = true;
                System.out.println("✅ Twilio inicializado correctamente");
            } catch (Exception e) {
                System.out.println("⚠️ Error al inicializar Twilio: " + e.getMessage());
                twilioConfigurado = false;
            }
        } else {
            System.out.println("⚠️ Twilio NO configurado. Configura las credenciales en application.properties");
            System.out.println("   Los mensajes de WhatsApp se mostrarán en consola.");
        }
    }

    /**
     * Envía un pedido por WhatsApp
     * 
     * Si Twilio no está configurado, muestra el mensaje en consola
     * (útil para desarrollo sin tener cuenta Twilio)
     */
    public void enviarPedidoPorWhatsApp(Pedido pedido) {
        String mensaje = formatearMensajePedido(pedido);

        if (!twilioConfigurado) {
            // Modo desarrollo: Mostrar en consola
            System.out.println("\n" + "=".repeat(50));
            System.out.println("📱 MENSAJE DE WHATSAPP (SIMULADO)");
            System.out.println("=".repeat(50));
            System.out.println(mensaje);
            System.out.println("=".repeat(50) + "\n");
            return;
        }

        try {
            // Enviar mensaje real usando Twilio
            Message message = Message.creator(
                    new PhoneNumber(toNumber),      // Número destino
                    new PhoneNumber(fromNumber),    // Número origen (Twilio)
                    mensaje                         // Contenido del mensaje
            ).create();

            System.out.println("✅ WhatsApp enviado. SID: " + message.getSid());

        } catch (Exception e) {
            System.err.println("❌ Error al enviar WhatsApp: " + e.getMessage());
            // No lanzamos excepción para que el pedido no falle por esto
        }
    }

    /**
     * Formatea el pedido como mensaje de texto legible
     * 
     * Crea un mensaje bonito con emojis para WhatsApp
     */
    private String formatearMensajePedido(Pedido pedido) {
        // Formato de moneda argentina
        NumberFormat formatoPesos = NumberFormat.getCurrencyInstance(new Locale("es", "AR"));

        StringBuilder mensaje = new StringBuilder();
        
        // Encabezado
        mensaje.append("🛒 *NUEVO PEDIDO*\n\n");
        mensaje.append("📋 Pedido #").append(pedido.getId()).append("\n");
        mensaje.append("👤 Cliente: ").append(pedido.getNombreCliente()).append("\n");
        mensaje.append("📞 Teléfono: ").append(pedido.getTelefonoCliente()).append("\n");
        
        if (pedido.getDireccionEntrega() != null && !pedido.getDireccionEntrega().isEmpty()) {
            mensaje.append("📍 Dirección: ").append(pedido.getDireccionEntrega()).append("\n");
        }
        
        mensaje.append("📅 Fecha: ").append(pedido.getFechaCreacion().toString()).append("\n");
        
        // Separador
        mensaje.append("\n━━━━━━━━━━━━━━━━━━━━\n\n");
        
        // Lista de productos
        mensaje.append("*PRODUCTOS:*\n\n");

        for (ItemPedido item : pedido.getItems()) {
            mensaje.append("• ")
                   .append(item.getProducto().getNombre())
                   .append(" x").append(item.getCantidad())
                   .append(" - ").append(formatoPesos.format(item.getSubtotal()))
                   .append("\n");
        }

        // Total
        mensaje.append("\n━━━━━━━━━━━━━━━━━━━━\n");
        mensaje.append("💰 *TOTAL: ").append(formatoPesos.format(pedido.getTotal())).append("*\n");
        mensaje.append("━━━━━━━━━━━━━━━━━━━━\n\n");
        
        // Estado
        mensaje.append("📦 Estado: ").append(pedido.getEstado().name());

        return mensaje.toString();
    }
}

