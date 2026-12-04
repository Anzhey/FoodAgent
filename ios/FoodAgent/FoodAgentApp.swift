import SwiftUI

@main
struct FoodAgentApp: App {
    @State private var chats: [Chat] = []
    @State private var selected = 0
    @State private var history = false

    var body: some Scene {
        WindowGroup {
            NavigationStack {
                Group {
                    if chats.isEmpty {
                        Text("Не удалось прочитать рецепты")
                    } else {
                        ChatView(chat: chats[selected]) { history = true }
                            .id(selected)
                    }
                }
                .navigationDestination(isPresented: $history) {
                    VStack(spacing: 0) {
                        Header(title: "История чатов", action: { history = false })
                        ScrollView {
                            LazyVStack(spacing: 4) {
                                ForEach(chats.indices, id: \.self) { index in
                                    Button {
                                        selected = index
                                        history = false
                                    } label: {
                                        HistoryRow(chat: chats[index], active: selected == index)
                                    }
                                    .buttonStyle(.borderless)
                                }
                            }.padding(10)
                        }
                    }
                    .background(Color.cream)
                    .toolbar(.hidden, for: .navigationBar)
                }
            }
            .foregroundColor(.ink)
            .preferredColorScheme(.light)
            .onAppear {
                guard chats.isEmpty,
                      let url = Bundle.main.url(forResource: "chats", withExtension: "json"),
                      let data = try? Data(contentsOf: url),
                      let items = try? JSONDecoder().decode([Dialogue].self, from: data) else { return }
                chats = items.map { Chat($0) }
            }
        }
    }
}

struct Header: View {
    let title: String
    let action: () -> Void
    private var isChat: Bool { title == "FoodAgent" }

    var body: some View {
        HStack {
            if isChat { Chef() }
            Text(title).font(.title3.bold())
        }
        .frame(maxWidth: .infinity, minHeight: 56)
        .overlay(alignment: .leading) {
            Button(action: action) {
                Image(systemName: isChat ? "line.3.horizontal" : "chevron.left")
                    .font(.title3.weight(.medium)).frame(width: 48, height: 48)
            }
            .foregroundColor(.herb)
            .accessibilityLabel(isChat ? "История чатов" : "Назад")
            .padding(.leading, 4)
        }
        Divider()
    }
}

struct HistoryRow: View {
    @ObservedObject var chat: Chat
    let active: Bool

    var body: some View {
        VStack(alignment: .leading, spacing: 6) {
            HStack(alignment: .firstTextBaseline) {
                Text(chat.dialogue.title).font(.headline).foregroundColor(active ? .herb : .ink)
                Spacer()
                Text(chat.time).font(.footnote).fixedSize()
            }
            Text(chat.messages.last?.text ?? "").lineLimit(1).font(.subheadline)
        }
        .foregroundColor(Color(white: 0.36))
        .padding(14)
        .background(active ? Color.pistachio.opacity(0.62) : .clear,
                    in: RoundedRectangle(cornerRadius: 14))
        .contentShape(Rectangle())
    }
}

struct ChatView: View {
    @ObservedObject var chat: Chat
    let openHistory: () -> Void
    @FocusState private var focused: Bool

    var body: some View {
        VStack(spacing: 0) {
            Header(title: "FoodAgent") {
                focused = false
                openHistory()
            }
            ScrollViewReader { proxy in
                ScrollView {
                    VStack(spacing: 16) {
                        ForEach(chat.messages) { message in
                            if message.user {
                                Text(message.text)
                                    .padding(.horizontal, 14).padding(.vertical, 10)
                                    .background(Color.pistachio, in: RoundedRectangle(cornerRadius: 17))
                                    .padding(.leading, 44)
                                    .frame(maxWidth: .infinity, alignment: .trailing)
                            } else {
                                HStack(alignment: .top, spacing: 10) {
                                    Chef()
                                    Text(message.text).frame(maxWidth: .infinity, alignment: .leading)
                                }
                                if let recipe = message.recipe {
                                    RecipeCard(recipe: recipe, expanded: $chat.expanded)
                                }
                            }
                        }
                        if chat.typing {
                            HStack {
                                Chef()
                                Text("FoodAgent печатает…").italic().foregroundColor(Color(white: 0.37))
                                Spacer()
                            }
                        }
                        Color.clear.frame(height: 1).id("bottom")
                    }.padding(.horizontal, 16).padding(.top, 16)
                }
                .scrollDismissesKeyboard(.interactively)
                .onChange(of: chat.messages.count) { _ in
                    proxy.scrollTo("bottom", anchor: .bottom)
                }
            }
            Divider()
            HStack {
                TextField("Спросите о рецепте…", text: $chat.draft, axis: .vertical)
                    .lineLimit(1...4).focused($focused).padding(.leading, 16)
                Button(action: chat.send) {
                    Image(systemName: "arrow.up.circle.fill").font(.system(size: 34))
                        .frame(width: 44, height: 44)
                }
                .accessibilityLabel("Отправить")
                .foregroundColor(chat.draft.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty
                                 ? .gray : .herb)
                .disabled(chat.draft.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty)
            }
            .background(Color.black.opacity(0.05), in: RoundedRectangle(cornerRadius: 23))
            .padding(.horizontal, 14).padding(.vertical, 10)
        }
        .background(Color.cream)
        .toolbar(.hidden, for: .navigationBar)
    }
}
