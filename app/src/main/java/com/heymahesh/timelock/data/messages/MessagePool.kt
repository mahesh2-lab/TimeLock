package com.heymahesh.timelock.data.messages

import com.heymahesh.timelock.data.preferences.MessageTone

data class MessageTemplate(
    val id: String,
    val text: String,
    val tone: MessageTone
)

object MessagePool {

    val WARNING_MESSAGES = listOf(
        MessageTemplate("w1", "{name}, {time} left on {app}. Last scroll energy only! 🚀", MessageTone.FUNNY),
        MessageTemplate("w2", "{app} clock is ticking, {name}. Choose your final scroll wisely! 😄", MessageTone.FUNNY),
        MessageTemplate("w3", "{name}, {time} remaining on {app}. Time to wrap up like a pro! ✨", MessageTone.FUNNY),
        MessageTemplate("w4", "Final {time} alert for {app}! Give your thumb a high five, {name}! 👍", MessageTone.FUNNY),
        MessageTemplate("w5", "{name}, {app} is about to enter sleep mode in {time}. Prepare for landing! 🛬", MessageTone.FUNNY),
        MessageTemplate("w6", "Just {time} left on {app}, {name}. Make this last minute legendary! 🌟", MessageTone.FUNNY),
        MessageTemplate("w7", "{name}, {app} countdown started: {time} left. High speed scrolling active! ⚡", MessageTone.FUNNY),
        MessageTemplate("w8", "{name}, {time} left! Your thumbs have performed admirably today! 🏆", MessageTone.FUNNY),
        MessageTemplate("w9", "Hey {name}, {time} left on {app}. Time to say see ya later! 👋", MessageTone.SWEET),
        MessageTemplate("w10", "Sweet reminder {name}: {time} left on {app}. You've done great today! 💛", MessageTone.SWEET),
        MessageTemplate("w11", "{name}, {time} left on {app}. Gentle pause incoming! 🌸", MessageTone.SWEET),
        MessageTemplate("w12", "{name}, {time} left on {app}. Lock mode approaching as scheduled. 🔒", MessageTone.FIRM)
    )

    val BLOCK_MESSAGES = listOf(
        MessageTemplate("b1", "{app} is taking a nap now. Go touch some grass, {name}! 🌿", MessageTone.FUNNY),
        MessageTemplate("b2", "Mission accomplished {name}! {app} is locked for the day. 🏆", MessageTone.FUNNY),
        MessageTemplate("b3", "{app} has officially retired for tonight. Time to relax, {name}! 🛋️", MessageTone.FUNNY),
        MessageTemplate("b4", "No more {app} for today {name}! Your eyes will thank you later. 👀", MessageTone.FUNNY),
        MessageTemplate("b5", "{name}, you defeated {app} today! Victory is yours! 🎉", MessageTone.FUNNY),
        MessageTemplate("b6", "{app} is resting until tomorrow, {name}. Time for a real-world adventure! 🌍", MessageTone.FUNNY),
        MessageTemplate("b7", "{name}, {app} is officially closed. {friend} approves of this break! 🙌", MessageTone.FUNNY),
        MessageTemplate("b8", "{app} limit reached! You reclaimed your evening, {name}! 💪", MessageTone.FUNNY),
        MessageTemplate("b9", "Awesome job today, {name}! {app} is taking a cozy rest. 🌙", MessageTone.SWEET),
        MessageTemplate("b10", "You did wonderful today {name}! {app} is paused till tomorrow. ❤️", MessageTone.SWEET),
        MessageTemplate("b11", "{app} is locked. See you tomorrow, {name}! ✨", MessageTone.SWEET),
        MessageTemplate("b12", "{app} limit reached for today, {name}. Access locked until reset. 🔒", MessageTone.FIRM)
    )

    val MEME_JOKES = listOf(
        "Screen time: 1, {name}'s Thumbs: 0 😂",
        "Legend says if you put your phone down, the real world gets 4K graphics! 🌈",
        "{name}'s battery: 100%, {app}'s time: 0% ⚡",
        "Breaking news: {name} successfully survived leaving {app}! 📰",
        "Your thumb called {name}, it wants a 5-minute coffee break ☕",
        "{friend} sends a high five from across the digital universe! 🖐️",
        "Plot twist: The outside world has zero lag! 🚀"
    )

    val SUGGESTION_CHIPS = listOf(
        "Drink water 💧" to "Drink a fresh glass of water. Hydration bonus unlocked!",
        "30-second stretch 🧘" to "Do a quick 30-second shoulder & neck stretch!",
        "5-minute walk 🚶" to "Take a 5-minute stroll around your room or balcony!",
        "Call {friend} 📞" to "Give {friend} a quick call or text!",
        "Listen to a song 🎵" to "Play your favorite upbeat track right now!"
    )
}
