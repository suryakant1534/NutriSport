package com.nutrisport.shared.domain

import com.nutrisport.shared.Constants
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OrderRequest(
    val intent: Intent,
    @SerialName("purchase_units")
    val purchaseUnits: List<PurchaseUnit>,
    @SerialName("payment_source")
    val paymentSource: PaymentSource = PaymentSource(),
)

@Serializable
data class PaymentSource(
    val paypal: Paypal = Paypal()
)

@Serializable
data class Paypal(
    @SerialName("experience_context")
    val experienceContext: ExperienceContext = ExperienceContext(),
)

@Serializable
data class ExperienceContext(
    @SerialName("brand_name")
    val brandName: String = "Nutrisport",
    @SerialName("shipping_preference")
    val shippingPreference: ShippingPreference = ShippingPreference.GET_FROM_FILE,
    @SerialName("contact_preference")
    val contactPreference: ContactPreference = ContactPreference.NO_CONTACT_INFO,
    @SerialName("landing_page")
    val landingPage: LandingPage = LandingPage.LOGIN,
    @SerialName("user_action")
    val userAction: UserAction = UserAction.PAY_NOW,
    @SerialName("payment_method_preference")
    val paymentMethodPreference: PaymentMethodPreference = PaymentMethodPreference.IMMEDIATE_PAYMENT_REQUIRED,
    val locale: String = "en-IN",
    @SerialName("return_url")
    val returnUrl: String = Constants.PAYPAL_RETURN_URL,
    @SerialName("cancel_url")
    val cancelUrl: String = Constants.PAYPAL_CANCEL_URL,
)

@Serializable
enum class PaymentMethodPreference {
    UNRESTRICTED,
    IMMEDIATE_PAYMENT_REQUIRED,
}

@Serializable
enum class UserAction {
    CONTINUE,
    PAY_NOW,
}

@Serializable
enum class LandingPage {
    LOGIN,
    GUEST_CHECKOUT,
    NO_PREFERENCE,
    BILLING,
}

@Serializable
enum class ContactPreference {
    NO_CONTACT_INFO,
    UPDATE_CONTACT_INFO,
    RETAIN_CONTACT_INFO,
}

@Serializable
enum class ShippingPreference {
    GET_FROM_FILE,
    NO_SHIPPING,
    SET_PROVIDED_ADDRESS,
}

@Serializable
enum class Intent {
    CAPTURE,
    AUTHORIZE,
}

@Serializable
data class PurchaseUnit(
    @SerialName("reference_id")
    val referenceId: String? = null,
    @SerialName("invoice_id")
    val invoiceId: String? = null,
    val amount: AmountDetail,
    val payee: Payee? = null,
    val shipping: Shipping? = null,
    val items: List<Item>
)

@Serializable
data class Payee(
    @SerialName("email_address")
    val emailAddress: String,
    @SerialName("merchant_id")
    val merchantId: String,
    @SerialName("display_data")
    val displayData: DisplayData,
)

@Serializable
data class DisplayData(
    @SerialName("brand_name")
    val brandName: String,
)

@Serializable
data class AmountDetail(
    @SerialName("currency_code")
    val currencyCode: String,
    val value: String,
    val breakdown: Breakdown? = null,
)

@Serializable
data class Breakdown(
    @SerialName("item_total")
    val itemTotal: Amount,
    val shipping: Amount? = null,
    val handling: Amount? = null,
    @SerialName("tax_total")
    val taxTotal: Amount? = null,
    val insurance: Amount? = null,
    @SerialName("shipping_discount")
    val shippingDiscount: Amount? = null,
    @SerialName("discount")
    val discount: Amount? = null,
)

@Serializable
data class Item(
    val name: String,
    val description: String,
    @SerialName("unit_amount")
    val unitAmount: Amount,
    val quantity: String,
    val category: Category = Category.PHYSICAL_GOODS,
    val sku: String? = null,
    @SerialName("image_url")
    val imageUrl: String? = null,
    val url: String? = null,
    val upc: Upc? = null,
)

@Serializable
enum class Category {
    PHYSICAL_GOODS,
    DIGITAL_GOODS,
    DONATION,
}

@Serializable
data class Upc(
    val type: UpcType,
    val code: String,
)

@Serializable
enum class UpcType {
    @SerialName("UPC-A")
    UPC_A,

    @SerialName("UPC-B")
    UPC_B,

    @SerialName("UPC-C")
    UPC_C,

    @SerialName("UPC-D")
    UPC_D,

    @SerialName("UPC-E")
    UPC_E,

    @SerialName("UPC-2")
    UPC_2,

    @SerialName("UPC-5")
    UPC_5,
}

@Serializable
data class Amount(
    @SerialName("currency_code")
    val currencyCode: String,
    val value: String,
)

@Serializable
data class Shipping(
    val name: Name,
    val address: Address,
)

@Serializable
data class Name(
    @SerialName("full_name")
    val fullName: String
)

@Serializable
data class Address(
    @SerialName("address_line_1")
    val addressLine1: String,
    @SerialName("address_line_2")
    val addressLine2: String? = null,
    @SerialName("admin_area_2")
    val city: String,
    @SerialName("admin_area_1")
    val state: String,
    @SerialName("postal_code")
    val postalCode: String,
    @SerialName("country_code")
    val countryCode: String,
)