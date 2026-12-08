
package ao.co.isptec.aplm.geskitinfo.ui.theme

import ao.co.isptec.aplm.geskitinfo.R
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Família principal: Bricolage Grotesque
val BricolageGrotesque = FontFamily(
    Font(
        resId = R.font.bricolage_grotesque_variable,
        weight = FontWeight.Normal
    ),
    Font(
        resId = R.font.bricolage_grotesque_variable,
        weight = FontWeight.SemiBold
    ),
    Font(
        resId = R.font.bricolage_grotesque_variable,
        weight = FontWeight.ExtraBold
    )
)

// Família monoespaçada: Martian Mono
val MartianMono = FontFamily(
    Font(
        resId = R.font.martian_mono_variable,
        weight = FontWeight.Normal
    ),
    Font(
        resId = R.font.martian_mono_variable,
        weight = FontWeight.SemiBold
    )
)

// Sistema tipográfico da aplicação
val Typography = Typography(

    // Título principal do ecrã
    displayLarge = TextStyle(
        fontFamily = BricolageGrotesque,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 40.sp,
        lineHeight = 40.sp
    ),

    // Título de cartões e blocos
    headlineLarge = TextStyle(
        fontFamily = BricolageGrotesque,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 26.sp,
        lineHeight = 28.sp
    ),

    // Subtítulos
    titleLarge = TextStyle(
        fontFamily = BricolageGrotesque,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 22.sp
    ),

    // Texto principal
    bodyLarge = TextStyle(
        fontFamily = BricolageGrotesque,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),

    // Texto secundário
    bodyMedium = TextStyle(
        fontFamily = BricolageGrotesque,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),

    // Botões e etiquetas
    labelLarge = TextStyle(
        fontFamily = BricolageGrotesque,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    )
)
