package com.mc88.vela.data

class ToolDef(val id: String, val label: String)

object ToolCatalog {
    val all = listOf(
        ToolDef("torch", "Torch"),
        ToolDef("camera", "Camera"),
        ToolDef("video", "Video"),
        ToolDef("screenshot", "Screenshot"),
        ToolDef("data", "Mobile data"),
        ToolDef("magnifier", "Magnifier"),
        ToolDef("wifi", "Wi-Fi"),
        ToolDef("hotspot", "Hotspot"),
        ToolDef("bluetooth", "Bluetooth"),
        ToolDef("airplane", "Airplane"),
        ToolDef("silent", "Silent"),
        ToolDef("rotate", "Auto-rotate"),
        ToolDef("location", "Location"),
        ToolDef("lock", "Lock screen")
    )

    val standardDefault = listOf(
        "torch", "screenshot", "data", "wifi", "bluetooth", "airplane", "silent", "rotate", "location", "lock"
    )

    val seniorDefault = listOf(
        "torch", "camera", "video", "screenshot", "data", "magnifier", "wifi", "hotspot"
    )
}
