import SwiftUI
import Shared

struct LandingView: View {
    let onLogin: () -> Void
    let onGetStarted: () -> Void
    
    var body: some View {
        ZStack {
            LinearGradient(
                colors: [Color.accentColor.opacity(0.15), Color(.systemBackground)],
                startPoint: .topLeading,
                endPoint: .bottomTrailing
            )
            .ignoresSafeArea()
            
            VStack(spacing: 32) {
                Spacer()
                header
                illustration
                Spacer()
                buttons
            }
            .padding(.horizontal, 28)
            .padding(.vertical, 40)
        }
    }
}

private extension LandingView {
    var header: some View {
        VStack(spacing: 10) {
            Text("Equidate")
                .font(.system(size: 48, weight: .bold, design: .rounded))
                .foregroundStyle(.primary)
                .shadow(color: .black.opacity(0.1), radius: 4, x: 0, y: 2)
            Text("Invest smarter. Trade better.")
                .font(.headline)
                .foregroundStyle(.secondary)
        }
        .multilineTextAlignment(.center)
    }
    
    var illustration: some View {
        Image(resource: \.logo)
            .resizable()
            .scaledToFit()
            .frame(height: 250)
            .clipShape(RoundedRectangle(cornerRadius: 24, style: .continuous))
            .shadow(color: .black.opacity(0.15), radius: 12, x: 0, y: 8)
            .padding(.horizontal, 12)
            .transition(.opacity.combined(with: .scale))
            .animation(.easeOut(duration: 0.6), value: 1)
    }
    
    var buttons: some View {
        VStack(spacing: 14) {
            Button(action: { onLogin() }) {
                Text("Log In")
                    .frame(maxWidth: .infinity)
            }
            .buttonStyle(PrimaryCapsuleButtonStyle())
            
            Button(action: { onGetStarted() }) {
                Text("Don't have an account yet? Get started")
                    .font(.body)
                    .foregroundStyle(Color.secondary)
            }
        }
        .padding(.horizontal, 8)
    }
}
