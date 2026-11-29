package id.santap.app

import androidx.annotation.StringRes
import id.santap.core.domain.model.ErrorType

@StringRes
fun ErrorType.messageRes(): Int = when (this) {
    ErrorType.NO_CONNECTION -> R.string.message_no_connection
    ErrorType.NOT_FOUND -> R.string.message_not_found
    ErrorType.SERVER -> R.string.message_server_error
}
