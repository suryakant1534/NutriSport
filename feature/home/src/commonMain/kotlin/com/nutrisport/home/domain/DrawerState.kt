package com.nutrisport.home.domain

enum class DrawerState {
    Opened,
    Closed,
}

fun DrawerState.isOpened() = this == DrawerState.Opened

fun DrawerState.toggle() = if (isOpened()) DrawerState.Closed else DrawerState.Opened