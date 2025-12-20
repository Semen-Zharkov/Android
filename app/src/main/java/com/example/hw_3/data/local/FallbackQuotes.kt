package com.example.hw_3.data.local

import com.example.hw_3.data.remote.dto.QuoteDto

/**
 * Fallback данные для случаев, когда API недоступен
 */
object FallbackQuotes {
    val quotes: List<QuoteDto> = listOf(
        QuoteDto("I am the one who knocks!", "Walter White"),
        QuoteDto("Say my name.", "Walter White"),
        QuoteDto("I did it for me. I liked it. I was good at it.", "Walter White"),
        QuoteDto("We're done when I say we're done.", "Walter White"),
        QuoteDto("Tread lightly.", "Walter White"),
        QuoteDto("I'm not in danger, Skyler. I am the danger!", "Walter White"),
        QuoteDto("Chemistry is, well technically, chemistry is the study of matter.", "Walter White"),
        QuoteDto("I watched Jane die. I could have saved her. But I didn't.", "Walter White"),
        QuoteDto("You're a blowfish. A blowfish!", "Jesse Pinkman"),
        QuoteDto("Yeah, science!", "Jesse Pinkman"),
        QuoteDto("I'm the bad guy.", "Walter White"),
        QuoteDto("If that's true, if you don't know who I am, then maybe your best course would be to tread lightly.", "Walter White"),
        QuoteDto("I am not in the meth business. I am in the empire business.", "Walter White"),
        QuoteDto("I did it for my family.", "Walter White"),
        QuoteDto("No more half measures.", "Mike Ehrmantraut"),
        QuoteDto("Just because you shot Jesse James doesn't make you Jesse James.", "Mike Ehrmantraut"),
        QuoteDto("I'm the one who knocks!", "Walter White"),
        QuoteDto("Stay out of my territory.", "Walter White"),
        QuoteDto("I'm in the empire business.", "Walter White"),
        QuoteDto("I won.", "Walter White")
    )
}

