//
//  RoundedField+Equidate.swift
//  Equidate
//
//  Created by Mingchung Xia on 2025-10-06.
//

import SwiftUI

extension View {
    func roundedField() -> some View {
        self
            .padding(.horizontal, 12)
            .padding(.vertical, 12)
            .background(
                RoundedRectangle(cornerRadius: 14, style: .continuous)
                    .fill(Color(.secondarySystemBackground))
            )
            .overlay(
                RoundedRectangle(cornerRadius: 14, style: .continuous)
                    .strokeBorder(.separator.opacity(0.6))
            )
    }
}
