import SwiftUI

extension Color {
    static let cream = Color(red: 0.98, green: 0.976, blue: 0.953)
    static let herb = Color(red: 0.28, green: 0.405, blue: 0.21)
    static let pistachio = Color(red: 0.86, green: 0.92, blue: 0.76)
    static let ink = Color(red: 0.145, green: 0.157, blue: 0.125)
}

struct Chef: View {
    var body: some View {
        Circle().fill(Color.herb)
            .overlay {
                Path { path in
                    path.move(to: CGPoint(x: 10, y: 20))
                    path.addCurve(to: CGPoint(x: 11, y: 10),
                                  control1: CGPoint(x: 3, y: 19), control2: CGPoint(x: 4, y: 9))
                    path.addCurve(to: CGPoint(x: 21, y: 10),
                                  control1: CGPoint(x: 12, y: 4), control2: CGPoint(x: 20, y: 4))
                    path.addCurve(to: CGPoint(x: 22, y: 20),
                                  control1: CGPoint(x: 28, y: 9), control2: CGPoint(x: 29, y: 19))
                    path.addLines([CGPoint(x: 22, y: 20), CGPoint(x: 22, y: 25),
                                   CGPoint(x: 10, y: 25), CGPoint(x: 10, y: 20)])
                    path.move(to: CGPoint(x: 13, y: 21))
                    path.addLine(to: CGPoint(x: 19, y: 21))
                }.stroke(.white, style: StrokeStyle(lineWidth: 1.7, lineCap: .round, lineJoin: .round))
            }
            .frame(width: 32, height: 32)
            .accessibilityHidden(true)
    }
}

struct RecipeCard: View {
    let recipe: Recipe
    @Binding var expanded: Bool

    var body: some View {
        VStack(alignment: .leading, spacing: 10) {
            if let photo = recipe.photo, let image = UIImage(named: photo) {
                Color.cream
                    .aspectRatio(image.size.height > image.size.width ? 1.25 : 2.15, contentMode: .fit)
                    .overlay(Image(uiImage: image).resizable().scaledToFill())
                    .clipShape(RoundedRectangle(cornerRadius: 13))
                    .accessibilityLabel(recipe.name)
            }
            Text(recipe.name).font(.title3.bold())
            Text(recipe.description).font(.subheadline).foregroundColor(Color(white: 0.37))
            Label(recipe.info, systemImage: "clock").font(.subheadline).foregroundColor(.herb)
            Text("Ингредиенты").font(.headline).padding(.top, 3)
            ForEach(recipe.ingredients.indices, id: \.self) { index in
                HStack(alignment: .firstTextBaseline) {
                    Text(recipe.ingredients[index][0])
                    Spacer()
                    Text(recipe.ingredients[index][1])
                }.font(.subheadline)
                Divider()
            }
            if expanded {
                ForEach(recipe.steps.indices, id: \.self) { index in
                    HStack(alignment: .top) {
                        Text("\(index + 1)").bold().foregroundColor(.herb)
                        Text(recipe.steps[index]).fixedSize(horizontal: false, vertical: true)
                    }
                }
            }
            Button {
                expanded.toggle()
            } label: {
                HStack {
                    Text(expanded ? "Скрыть приготовление" : "Показать приготовление")
                    Image(systemName: expanded ? "chevron.up" : "chevron.down")
                }.font(.headline).frame(maxWidth: .infinity, minHeight: 40, alignment: .leading)
            }.foregroundColor(.herb)
        }
        .padding(12)
        .background(.white, in: RoundedRectangle(cornerRadius: 20))
        .overlay(RoundedRectangle(cornerRadius: 20).stroke(.black.opacity(0.15)))
    }
}
