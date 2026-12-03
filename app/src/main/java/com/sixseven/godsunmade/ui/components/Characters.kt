package com.sixseven.godsunmade.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sixseven.godsunmade.data.model.Character
import com.sixseven.godsunmade.ui.theme.*

// imagen del personaje, si no hay foto mostramos la inicial
@Composable
fun CharacterAvatar(character: Character, modifier: Modifier = Modifier, height: Dp = 200.dp) {
    val res = drawableFor(character.imagen)
    Box(
        modifier.fillMaxWidth().height(height).background(Pausa),
        contentAlignment = Alignment.Center,
    ) {
        if (res != null) {
            Image(
                painterResource(res), character.nombre, Modifier.fillMaxSize(),
                contentScale = if (character.esPrincipal) ContentScale.Fit else ContentScale.Crop,
            )
        } else {
            Text(character.nombre.take(1), style = MaterialTheme.typography.displayMedium, color = Oro)
        }
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent, Pausa.copy(alpha = 0.7f)))))
    }
}

@Composable
fun TagLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(),
        modifier.background(OxidoOscuro).border(1.dp, Cobre).padding(horizontal = 8.dp, vertical = 3.dp),
        style = MaterialTheme.typography.labelSmall,
        color = Marfil,
    )
}

// recuadro con el objetivo principal del personaje
@Composable
fun ObjectiveBlock(text: String, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().background(Sombra.copy(alpha = 0.6f)).height(IntrinsicSize.Min)) {
        Box(Modifier.width(4.dp).fillMaxHeight().background(Peligro))
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("OBJETIVO PRINCIPAL", style = MaterialTheme.typography.labelMedium, color = Oro)
            Text(text, style = MaterialTheme.typography.bodyMedium, color = Marfil)
        }
    }
}

private val cardShape = RoundedCornerShape(2.dp)

// tarjeta de enemigo o jefe que sale en la lista
@Composable
fun CharacterCard(character: Character, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = Ciruela),
        border = BorderStroke(if (character.esJefe) 2.dp else 1.dp, Cobre),
    ) {
        CharacterAvatar(character, height = if (character.esJefe) 240.dp else 190.dp)
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(character.nombre.uppercase(), style = MaterialTheme.typography.titleLarge, color = Marfil)
            if (character.etiqueta != null) TagLabel(character.etiqueta)
            // si hay resumen mostramos solo eso (maximo 3 lineas), si no la descripcion de siempre
            Text(
                character.resumen ?: character.descripcion,
                style = MaterialTheme.typography.bodyMedium,
                color = Apagado,
                maxLines = if (character.resumen != null) 3 else Int.MAX_VALUE,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

// tarjeta grande del protagonista, con su objetivo abajo
@Composable
fun FeaturedCharacterCard(character: Character, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = Ciruela),
        border = BorderStroke(2.dp, Cobre),
    ) {
        Box {
            CharacterAvatar(character, height = 300.dp)
            Text(
                "GODS UNMADE",
                Modifier.align(Alignment.BottomStart).padding(12.dp),
                style = MaterialTheme.typography.labelSmall,
                color = Oro,
            )
        }
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (character.etiqueta != null) TagLabel(character.etiqueta)
            Text(character.nombre, style = MaterialTheme.typography.headlineMedium, color = Marfil)
            Text(character.descripcion, style = MaterialTheme.typography.bodyMedium, color = Apagado)
            if (character.objetivo != null) ObjectiveBlock(character.objetivo)
        }
    }
}

private val previewHero = Character(
    "aren", "Aren", "principal", "PERSONAJE PRINCIPAL",
    "Aren es un ser semihumano marcado por grietas divinas.", "Recuperar el Aspecto Divino de Hermes.", "protagonista",
)
private val previewBoss = Character(
    "phylax", "Phylax", "jefe", "JEFE DE LA DEMO", "Guardián principal de la demo.", null, "phylax",
    resumen = "Resumen corto de la historia del guardián, se corta a las tres lineas con puntos suspensivos.",
)

@Preview(showBackground = true, backgroundColor = 0xFF100C12)
@Composable
private fun FeaturedPreview() = GodsUnmadeTheme { FeaturedCharacterCard(previewHero, {}) }

@Preview(showBackground = true, backgroundColor = 0xFF100C12)
@Composable
private fun CharacterCardPreview() = GodsUnmadeTheme { CharacterCard(previewBoss, {}) }

@Preview
@Composable
private fun CharacterAvatarPreview() = GodsUnmadeTheme { CharacterAvatar(previewBoss, height = 120.dp) }
