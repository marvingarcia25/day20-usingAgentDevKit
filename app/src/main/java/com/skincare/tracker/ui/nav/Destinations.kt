package com.skincare.tracker.ui.nav

/** Routes used by the bottom navigation and the screens it links to. */
object Destinations {
    const val TIMELINE = "timeline"
    const val PRODUCTS = "products"
    const val CHECKIN = "checkin"
    const val ADD_EDIT_PRODUCT = "product_edit"

    /** Argument name used by [CHECKIN] and [ADD_EDIT_PRODUCT] for the entity being edited. */
    const val ARG_ID = "id"

    const val CHECKIN_ROUTE = "$CHECKIN?$ARG_ID={$ARG_ID}"
    const val ADD_EDIT_PRODUCT_ROUTE = "$ADD_EDIT_PRODUCT?$ARG_ID={$ARG_ID}"

    /** Sentinel value for [ARG_ID] meaning "create new" rather than "edit existing". */
    const val NEW_ID = -1L
}
