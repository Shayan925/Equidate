//
//  StockListItemView.swift
//  Equidate
//
//  Created by Mingchung Xia on 2025-09-20.
//

import Foundation
import SwiftUI
import Shared

struct StockListItemView: View {
    let stock: Stock
    
    private var color: Color {
        switch stock.priceDirection {
        case .up: .green
        case .down: .red
        case .neutral: .gray
        }
    }
    
    var body: some View {
        HStack {
            StockLogo(stock: stock)
                .frame(width: 40, height: 40)
            VStack(alignment: .leading) {
                Text(stock.ticker)
                    .fontWeight(.bold)
                Text(stock.labelName)
                    .font(.caption)
            }
            Spacer()
            VStack(alignment: .trailing) {
                Text(stock.labelPrice)
                    .font(.subheadline)
                    .fontWeight(.semibold)
                    .monospacedDigit()
                    .foregroundStyle(color)
                Text(stock.labelChangePercentage)
                    .monospacedDigit()
                    .font(.caption)
                    .foregroundStyle(color)
                    .background(color.opacity(0.2))
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .contentShape(Rectangle())
    }
}
