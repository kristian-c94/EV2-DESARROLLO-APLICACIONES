package com.duoc.madera.ui.screens
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
@Preview(name = "ExtraCompact", widthDp = 300, heightDp = 600)
@Preview(name = "Compact",widthDp = 360, heightDp =800 )
@Preview(name= "Medium", widthDp = 460, heightDp =900 )
@Preview(name = "SmallMedium", widthDp = 420, heightDp = 860)
@Preview(name = "Large", widthDp =560 , heightDp = 1000)
@Preview(name = "ExtraLarge", widthDp = 720, heightDp = 1500)
@Composable
fun PreviewCompact() {
    HomeScreenS()
}
