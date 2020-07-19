import React, {FC, useEffect, useState} from 'react';
import {connect} from "react-redux";
import {StateProps, stateToProps} from "../../../../store/appStore";
import {Statistics} from "../../../../http/httpTypes";
import {stats} from "../../../../http/http";
import {Cell, Legend, Pie, PieChart, PieLabelRenderProps} from "recharts";
import './Stats.css'

interface IProps extends StateProps {
    display: boolean
}

const COLORS = ['#0088FE', '#00C49F', '#FFBB28', '#FF8042'];

interface Key {
    name: string
    value: number
}

const Stats: FC<IProps> = (props: IProps) => {

    const [genStats, setGenStats] = useState()
    const [display, setDisplay] = useState<boolean>(props.display)

    useEffect(() => {
        setDisplay(props.display)
    }, [props.display])

    useEffect(() => {
        if (props.token !== '' && display)
            stats(props.token, 'pt').then(
                res => {
                    let data: Statistics = res.data
                    let userStats : Key[] = [
                        {name: 'User', value: data.end},
                        {name: 'Premium', value: data.premium},
                        {name: 'BackOffice', value: data.backOffice},
                        {name: 'Root', value: data.root}]
                    let pathStats : Key[] = [
                        {name: 'Diff 0', value: data.diff0Path},
                        {name: 'Diff 1', value: data.diff1Path},
                        {name: 'Diff 2', value: data.diff2Path},
                        {name: 'Diff 3', value: data.diff3Path}
                    ]
                    setGenStats([userStats, pathStats])
                }
            )
    }, [props.token])

    const renderCustomizedLabel = (props: any) => {
        const RADIAN = Math.PI / 180
        const radius = props.innerRadius + (props.outerRadius - props.innerRadius) * 0.5;
        const x = props.cx + radius * Math.cos(-props.midAngle * RADIAN);
        const y = props.cy + radius * Math.sin(-props.midAngle * RADIAN);
        return (
            <text x={x} y={y} fill="white" textAnchor={x > props.cx ? 'start' : 'end'} dominantBaseline="central">
                {`${(props.percent * 100).toFixed(0)}%`}
            </text>
        )
    }

    return (
        <>
            {genStats !== undefined ?
            <div className='charts-flex'>
                <PieChart width={400} height={400}>
                    <Pie data={genStats[0]} cx={200} cy={200}
                         labelLine={false} label={(props: PieLabelRenderProps) => renderCustomizedLabel(props)}
                         outerRadius={120} fill="#8884d8" dataKey="value">
                        {genStats[0].map((entry: Key, index: number) => <Cell key={`cell-${index}`}
                                                                 fill={COLORS[index % COLORS.length]}/>)}
                    </Pie>
                    <Legend/>
                </PieChart>
                <PieChart width={400} height={400}>
                    <Pie data={genStats[1]} cx={200} cy={200}
                         labelLine={false} label={(props: PieLabelRenderProps) => renderCustomizedLabel(props)}
                         outerRadius={120} fill="#8884d8" dataKey="value">
                        {genStats[1].map((entry: Key, index: number) => <Cell key={`cell-${index}`}
                                                                 fill={COLORS[index % COLORS.length]}/>)}
                    </Pie>
                    <Legend/>
                </PieChart>
            </div>
                : null}
        </>
    );
}

export default connect(stateToProps)(Stats);
  