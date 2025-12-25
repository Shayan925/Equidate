//
//  BadgeItem.swift
//  Equidate
//
//  Created by Mingchung Xia on 2025-09-20.
//

import Foundation
import SwiftUI

struct BadgeItem: View {
    var text: String
    var color: Color
    
    var body: some View {
        Text(text)
            .font(.footnote)
            .padding(.horizontal, 8)
            .padding(.vertical, 4)
            .background(
                Capsule()
                    .fill(color.opacity(0.2))
            )
            .foregroundStyle(color)
    }
}
