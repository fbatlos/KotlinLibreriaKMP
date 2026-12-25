package org.example.projects.ViewModel

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.browser.customtabs.CustomTabsIntent
import org.example.projects.NavController.AppRoutes
import org.example.projects.NavController.NavigationHandleDeepLink

@SuppressLint("StaticFieldLeak")
object AppContextProvider {
    lateinit var context: Context

     fun handleDeepLink(intent: Intent?) {
         val data = intent?.data?.toString()
        data?.let {
            when  {
                it.contains("/pago_exitoso") -> {
                    Log.d("DeepLink", "Vuelta del pago")
                    Toast.makeText(context, "Comprobando el pago", Toast.LENGTH_LONG).show()
                    // The link proves nothing: CarritoViewModel is already asking the API for the payment
                    NavigationHandleDeepLink.navigator.navigateTo(AppRoutes.Carrito)
                }
                it.contains("/pago_cancelado") -> {
                    Log.d("DeepLink", "Pago cancelado")
                    Toast.makeText(context, "Pago cancelado", Toast.LENGTH_LONG).show()
                    NavigationHandleDeepLink.carritoViewModel.cancelarEsperaPago()

                    NavigationHandleDeepLink.navigator.navigateTo(AppRoutes.Carrito)
                }

                else -> {
                    Toast.makeText(context, "El pago no se realizó", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

}




actual fun openUrl(url: String) {
    val context = AppContextProvider.context
    val builder = CustomTabsIntent.Builder()
    val customTabsIntent = builder.build()
    customTabsIntent.intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    customTabsIntent.launchUrl(context, Uri.parse(url))
}



actual fun registerDeepLinkHandler(onDeepLinkReceived: (String) -> Unit) {
}