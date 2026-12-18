package com.example.pemesanantiket

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// warna yang dipakai di halaman
val BiruUtama = Color(0xFF1E88E5)
val LatarHalaman = Color(0xFFF3F6FA)
val HijauTotal = Color(0xFF1B7A3A)
val MerahReset = Color(0xFFE53935)
val AbuKotak = Color(0xFFEEF1F5)

// harga satu tiket (konstanta, tidak berubah)
const val HARGA_TIKET = 25000L

// mengubah angka menjadi format rupiah, contoh 75000 -> Rp75.000
fun formatRupiah(nilai: Long): String {
    val angka = String.format("%,d", nilai).replace(",", ".")
    return "Rp$angka"
}

// composable induk: menyimpan state jumlah tiket (state hoisting)
@Composable
fun PemesananTiketScreen() {
    // rememberSaveable agar jumlah tidak hilang saat layar diputar
    var jumlahTiket by rememberSaveable { mutableIntStateOf(1) }
    // total dihitung ulang setiap terjadi recomposition
    val totalBayar = HARGA_TIKET * jumlahTiket

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LatarHalaman)
            .verticalScroll(rememberScrollState())
    ) {
        HeaderTiket()

        Column(
            modifier = Modifier
                .offset(y = (-24).dp)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(LatarHalaman)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            HargaTiketCard(harga = HARGA_TIKET)

            // state dikirim ke bawah, event dikirim ke atas lewat lambda
            JumlahTiketCard(
                jumlah = jumlahTiket,
                onKurang = { if (jumlahTiket > 1) jumlahTiket-- },
                onTambah = { jumlahTiket++ }
            )

            TotalBayarCard(total = totalBayar)

            ResetButton(onReset = { jumlahTiket = 1 })
        }
    }
}

// bagian atas berwarna biru berisi ikon dan judul
@Composable
fun HeaderTiket() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BiruUtama)
            .statusBarsPadding()
            .padding(top = 28.dp, bottom = 52.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Filled.ConfirmationNumber,
            contentDescription = "Ikon tiket",
            tint = Color.White,
            modifier = Modifier
                .size(64.dp)
                .rotate(-45f)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Pemesanan Tiket",
            color = Color.White,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Pesan tiket dengan mudah!",
            color = Color.White.copy(alpha = 0.9f),
            fontSize = 16.sp
        )
    }
}

// kartu putih yang dipakai ulang oleh setiap bagian
@Composable
fun KartuPutih(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
            content()
        }
    }
}

@Composable
fun HargaTiketCard(harga: Long) {
    KartuPutih {
        Text(text = "Harga Tiket", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Text(
            text = formatRupiah(harga),
            color = BiruUtama,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )
        Text(text = "per tiket", color = Color.Gray, fontSize = 14.sp)
    }
}

// composable stateless: hanya menerima jumlah dan dua event
@Composable
fun JumlahTiketCard(jumlah: Int, onKurang: () -> Unit, onTambah: () -> Unit) {
    KartuPutih {
        Text(text = "Jumlah Tiket", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TombolBulat(icon = Icons.Filled.Remove, deskripsi = "Kurangi tiket", onClick = onKurang)
            Box(
                modifier = Modifier
                    .width(110.dp)
                    .height(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(AbuKotak),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "$jumlah", fontSize = 28.sp, fontWeight = FontWeight.Bold)
            }
            TombolBulat(icon = Icons.Filled.Add, deskripsi = "Tambah tiket", onClick = onTambah)
        }
    }
}

@Composable
fun TombolBulat(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    deskripsi: String,
    onClick: () -> Unit
) {
    FilledIconButton(
        onClick = onClick,
        modifier = Modifier.size(56.dp),
        shape = CircleShape,
        colors = IconButtonDefaults.filledIconButtonColors(containerColor = BiruUtama)
    ) {
        Icon(imageVector = icon, contentDescription = deskripsi, tint = Color.White)
    }
}

@Composable
fun TotalBayarCard(total: Long) {
    KartuPutih {
        Text(text = "Total", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Text(
            text = formatRupiah(total),
            color = HijauTotal,
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// tombol reset mengembalikan jumlah tiket ke 1
@Composable
fun ResetButton(onReset: () -> Unit) {
    Button(
        onClick = onReset,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = MerahReset)
    ) {
        Icon(imageVector = Icons.Filled.Refresh, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = "RESET", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 760)
@Composable
fun PreviewPemesananTiket() {
    PemesananTiketScreen()
}
