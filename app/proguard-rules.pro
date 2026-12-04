# Reglas de R8 para lo que se resuelve por reflexion. El debug no pasa por R8:
# si una regla falta, el debug funciona y el release revienta al leer la
# primera respuesta de la API. Por eso existe la variante `pruebas`, que es un
# release contra staging: ahi se ve antes que en produccion.

# kotlinx.serialization busca los serializadores con `Companion.serializer()`.
# Acotado al paquete de los DTO (`datos.remoto`, como en Coordinadores): lo que
# tiene que sobrevivir intacto es lo que viaja por la red, no la app entera.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keepclassmembers @kotlinx.serialization.Serializable class mx.valeexpress.promotores.datos.remoto.** {
    *** Companion;
    *** serializer(...);
}
-keep,includedescriptorclasses class mx.valeexpress.promotores.datos.remoto.**$$serializer { *; }

# Retrofit 3 trae sus reglas para las interfaces de servicio. Los tipos
# genericos de retorno (Response<List<Foo>>) se leen por reflexion.
-keepattributes Signature, Exceptions
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
-keep,allowobfuscation,allowshrinking class retrofit2.Response

# OkHttp menciona clases opcionales que no estan en el APK.
-dontwarn okhttp3.internal.platform.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
