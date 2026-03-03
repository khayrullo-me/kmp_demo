package uz.mrkhayrullo.demo

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform