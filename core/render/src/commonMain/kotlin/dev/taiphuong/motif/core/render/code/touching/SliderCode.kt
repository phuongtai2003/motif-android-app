package dev.taiphuong.motif.core.render.code.touching

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.text
import dev.taiphuong.motif.domain.design.blocks.Block

internal fun sliderCode(block: Block, function: String): BlockCode =
    BlockCode("ValueSlider(${block.text(0)}, ${block.value(1)})", function)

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
private fun ValueSlider(name: String, percent: Int) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
