package dev.taiphuong.motif.core.render.code.compose.touching

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.compose.heightWhenStretched
import dev.taiphuong.motif.core.render.code.compose.text
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock

internal fun sliderCode(placed: PlacedBlock, function: String): BlockCode = BlockCode(
    "ValueSlider(${placed.block.text(0)}, ${placed.block.value(1)}${placed.heightWhenStretched()})",
    function,
)

internal val sliderWithThumb = slider(
    """
        Box(Modifier.fillMaxWidth().height(30.dp), contentAlignment = Alignment.CenterStart) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(TrackColor)
                    .border(BorderWidth, TextColor, CircleShape),
            ) {
                Box(Modifier.fillMaxWidth(percent / 100f).fillMaxHeight().background(Primary))
            }
            Box(
                Modifier
                    .align(BiasAlignment(horizontalBias = percent / 50f - 1, verticalBias = 0f))
                    .size(28.dp)
                    .background(ThumbEdge, CircleShape)
                    .padding(3.dp)
                    .background(Primary, CircleShape),
            )
        }
    """,
)

internal val sliderAsBlock = slider(
    """
        Box(
            Modifier
                .padding(vertical = 1.dp)
                .fillMaxWidth()
                .height(28.dp)
                .clip(SliderCorners)
                .background(TrackColor)
                .border(BorderWidth, TextColor, SliderCorners),
        ) {
            Box(Modifier.fillMaxWidth(percent / 100f).fillMaxHeight().background(Primary))
        }
    """,
)

private fun slider(track: String): String = $$"""
@Composable
private fun ValueSlider(name: String, percent: Int, height: Dp = 56.dp) {
    Column(Modifier.fillMaxWidth().height(height), verticalArrangement = Arrangement.SpaceBetween) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = name,
                modifier = Modifier.weight(1f),
                color = TextColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 18.sp,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
            )
            Text(
                text = "$percent%",
                color = TextColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 18.sp,
                maxLines = 1,
            )
        }
        $${track.trim()}
    }
}
"""
