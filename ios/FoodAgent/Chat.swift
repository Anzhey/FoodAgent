import SwiftUI

struct Recipe: Decodable {
    let name, info, description: String
    let ingredients: [[String]]
    let steps: [String]
    let photo: String?
}

struct Dialogue: Decodable {
    let title, question, answer, followUp, tip: String
    let days: Int
    let recipe: Recipe
}

struct Message: Identifiable {
    let id = UUID()
    let text: String
    let user: Bool
    var recipe: Recipe? = nil
}

@MainActor
final class Chat: ObservableObject, Identifiable {
    let dialogue: Dialogue
    @Published var messages: [Message]
    @Published var draft = ""
    @Published var expanded = false
    @Published var typing = false
    @Published var time: String
    private var pending: Task<Void, Never>?

    init(_ data: Dialogue) {
        dialogue = data
        messages = [Message(text: data.question, user: true),
                    Message(text: data.answer, user: false, recipe: data.recipe),
                    Message(text: data.followUp, user: true)]
        let date = Calendar.current.date(byAdding: .day, value: -data.days, to: Date()) ?? Date()
        let format = DateFormatter()
        format.locale = Locale(identifier: "ru_RU")
        format.dateFormat = "d MMMM"
        switch data.days {
        case 0: time = "Сегодня"
        case 1: time = "Вчера"
        default: time = format.string(from: date)
        }
    }

    func send() {
        let text = draft.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !text.isEmpty else { return }
        messages.append(Message(text: text, user: true))
        draft = ""
        time = Date().formatted(date: .omitted, time: .shortened)
        typing = true
        pending?.cancel()
        pending = Task {
            try? await Task.sleep(for: .milliseconds(1800))
            guard !Task.isCancelled else { return }
            typing = false
            let reply = text.localizedCaseInsensitiveContains("врем") ||
                text.localizedCaseInsensitiveContains("минут")
                ? dialogue.recipe.info : dialogue.tip
            messages.append(Message(text: reply, user: false))
            time = Date().formatted(date: .omitted, time: .shortened)
        }
    }
}
