//
//  CapsuleButtonStyle.swift
//  Equidate
//
//  Created by Mingchung Xia on 2025-10-06.
//

import SwiftUI

struct PrimaryCapsuleButtonStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .padding(.vertical, 14)
            .padding(.horizontal, 18)
            .background(
                LinearGradient(
                    colors: [Color.accentColor.opacity(0.95), Color.accentColor.opacity(0.75)],
                    startPoint: .topLeading,
                    endPoint: .bottomTrailing
                )
            )
            .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: 16, style: .continuous)
                    .strokeBorder(Color.white.opacity(configuration.isPressed ? 0.2 : 0.35), lineWidth: 1)
            )
            .shadow(color: Color.accentColor.opacity(configuration.isPressed ? 0.15 : 0.28), radius: configuration.isPressed ? 6 : 14, x: 0, y: configuration.isPressed ? 4 : 10)
            .scaleEffect(configuration.isPressed ? 0.98 : 1)
            .animation(.easeOut(duration: 0.15), value: configuration.isPressed)
            .foregroundStyle(.white)
    }
}
