//
//  Date+Equidate.swift
//  Equidate
//
//  Created by Mingchung Xia on 2025-11-10.
//

import Foundation
import Shared

extension Date {
    func toKotlinLocalDate() -> Kotlinx_datetimeLocalDate {
        let cal = Calendar.current
        let comps = cal.dateComponents([.year, .month, .day], from: self)
        return .init(
            year: Int32(comps.year!),
            monthNumber: Int32(comps.month!),
            dayOfMonth: Int32(comps.day!)
        )
    }
}
