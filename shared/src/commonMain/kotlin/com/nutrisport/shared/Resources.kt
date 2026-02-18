package com.nutrisport.shared

import nutrisport.shared.generated.resources.Res
import nutrisport.shared.generated.resources.back_arrow
import nutrisport.shared.generated.resources.book
import nutrisport.shared.generated.resources.cat
import nutrisport.shared.generated.resources.check
import nutrisport.shared.generated.resources.checkmark_image
import nutrisport.shared.generated.resources.close
import nutrisport.shared.generated.resources.delete
import nutrisport.shared.generated.resources.dollar
import nutrisport.shared.generated.resources.edit
import nutrisport.shared.generated.resources.google_logo
import nutrisport.shared.generated.resources.grid
import nutrisport.shared.generated.resources.home
import nutrisport.shared.generated.resources.india_flag
import nutrisport.shared.generated.resources.log_in
import nutrisport.shared.generated.resources.log_out
import nutrisport.shared.generated.resources.map_pin
import nutrisport.shared.generated.resources.menu
import nutrisport.shared.generated.resources.minus
import nutrisport.shared.generated.resources.paypal
import nutrisport.shared.generated.resources.plus
import nutrisport.shared.generated.resources.right_arrow
import nutrisport.shared.generated.resources.search
import nutrisport.shared.generated.resources.serbia_flag
import nutrisport.shared.generated.resources.shopping_cart
import nutrisport.shared.generated.resources.shopping_cart_image
import nutrisport.shared.generated.resources.unlock
import nutrisport.shared.generated.resources.usa_flag
import nutrisport.shared.generated.resources.user
import nutrisport.shared.generated.resources.vertical_menu
import nutrisport.shared.generated.resources.weight

object Resources {
    object Icon {
        val Plus by lazy { Res.drawable.plus }
        val Minus by lazy { Res.drawable.minus }
        val SignIn by lazy { Res.drawable.log_in }
        val SignOut by lazy { Res.drawable.log_out }
        val Unlock by lazy { Res.drawable.unlock }
        val Search by lazy { Res.drawable.search }
        val Person by lazy { Res.drawable.user }
        val Checkmark by lazy { Res.drawable.check }
        val Edit by lazy { Res.drawable.edit }
        val Menu by lazy { Res.drawable.menu }
        val BackArrow by lazy { Res.drawable.back_arrow }
        val RightArrow by lazy { Res.drawable.right_arrow }
        val Home by lazy { Res.drawable.home }
        val ShoppingCart by lazy { Res.drawable.shopping_cart }
        val Categories by lazy { Res.drawable.grid }
        val Dollar by lazy { Res.drawable.dollar }
        val MapPin by lazy { Res.drawable.map_pin }
        val Close by lazy { Res.drawable.close }
        val Book by lazy { Res.drawable.book }
        val VerticalMenu by lazy { Res.drawable.vertical_menu }
        val Delete by lazy { Res.drawable.delete }

        val Weight by lazy { Res.drawable.weight }
    }

    object Image {
        val ShoppingCart by lazy { Res.drawable.shopping_cart_image }
        val Checkmark by lazy { Res.drawable.checkmark_image }
        val Cat by lazy { Res.drawable.cat }
        val GoogleLogo by lazy { Res.drawable.google_logo }
        val PaypalLogo by lazy { Res.drawable.paypal }
    }

    object Flag {
        val India by lazy { Res.drawable.india_flag }
        val USA by lazy { Res.drawable.usa_flag }
        val Serbia by lazy { Res.drawable.serbia_flag }
    }
}