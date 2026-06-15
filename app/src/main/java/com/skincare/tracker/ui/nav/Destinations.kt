package com.skincare.tracker.ui.nav

/** Routes used by the bottom navigation and the screens it links to. */
object Destinations {
    const val ROUTINE = "routine"
    const val SKIN_LOG = "skin_log"
    const val PROGRESS = "progress"
    const val MORE = "more"
    const val ADD_EDIT_PRODUCT = "product_edit"

    /** Argument name used by [ADD_EDIT_PRODUCT] for the product being edited. */
    const val ARG_ID = "id"

    const val ADD_EDIT_PRODUCT_ROUTE = "$ADD_EDIT_PRODUCT?$ARG_ID={$ARG_ID}"

    /** Sentinel value for [ARG_ID] meaning "create new" rather than "edit existing". */
    const val NEW_ID = -1L
}
