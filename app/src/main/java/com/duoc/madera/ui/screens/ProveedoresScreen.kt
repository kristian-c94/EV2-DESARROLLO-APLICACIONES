package com.duoc.madera.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

data class Proveedor(
    val nombre: String,
    val especialidad: String,
    val telefono: String,
    val direccion: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProveedoresScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val proveedores = listOf(
        Proveedor("Aserradero Los Bosques S.A.", "Pino tratado, Roble y Vigas estructurales", "+56912345678", "Camino a Yungay Km 14, Chillán"),
        Proveedor("Maderas del Sur Austral", "Coigüe, Raulí y Maderas nativas secas", "+56987654321", "Parque Industrial, Valdivia"),
        Proveedor("Comercial Maderera e Impregnadora", "Pilotes, polines y madera autoclaves", "+56955554433", "Ruta 5 Sur Km 450, Los Ángeles"),
        Proveedor("Aserraderos y Ferretería La Cumbre", "Tabiquería, planchas y terciados", "+56977778899", "Av. Concha y Toro 3400, Puente Alto")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Directorio de Proveedores") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(proveedores) { prov ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(prov.nombre, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Text(prov.especialidad, style = MaterialTheme.typography.bodyMedium)
                        Text("📍 ${prov.direccion}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${prov.telefono}"))
                                    context.startActivity(intent)
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Llamar")
                            }

                            Button(
                                onClick = {
                                    val gmmIntentUri = Uri.parse("geo:0,0?q=${Uri.encode(prov.nombre + ", " + prov.direccion)}")
                                    val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
                                    context.startActivity(mapIntent)
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Mapa")
                            }
                        }
                    }
                }
            }
        }
    }
}
