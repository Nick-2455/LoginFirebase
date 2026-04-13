package pacheco.nicolas.login

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.database.FirebaseDatabase
import pacheco.nicolas.login.ui.theme.LoginTheme

class PrincipalActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LoginTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    PantallaPrincipal(Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun PantallaPrincipal(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var nombreUsuario by remember { mutableStateOf("...") }

    // Consultar nombre del usuario en Realtime Database
    LaunchedEffect(Unit) {
        val auth = Firebase.auth
        val uid = auth.currentUser?.uid
        if (uid != null) {
            val dbRef = FirebaseDatabase.getInstance("https://nickapp-38551-default-rtdb.firebaseio.com").getReference("users").child(uid)
            dbRef.get().addOnSuccessListener { snapshot ->
                nombreUsuario = snapshot.child("nombre_completo").value?.toString() ?: "Usuario"
            }.addOnFailureListener {
                nombreUsuario = "Error al cargar"
            }
        }
    }

    Column(
        modifier = modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Bienvenido", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(8.dp))
        Text(text = nombreUsuario, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(32.dp))

        Button(
            onClick = {
                Firebase.auth.signOut()
                val intent = Intent(context, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                context.startActivity(intent)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cerrar sesión")
        }
    }
}