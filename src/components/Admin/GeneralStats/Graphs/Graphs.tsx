import React, {FC, useEffect, useState} from 'react';
import {StateProps, stateToProps} from "../../../../store/appStore";
import {connect} from "react-redux";
import {stats} from "../../../../http/http";
import {
    Brush,
    CartesianGrid,
    Label,
    LabelList,
    Legend,
    Line,
    LineChart,
    Surface,
    Tooltip,
    XAxis,
    YAxis
} from "recharts";

interface IProps extends StateProps {
    selected: boolean
}

const Graphs: FC<IProps> = (props: IProps) => {

    const [data, setData] = useState([])

    useEffect(() => {
        if (props.token !== '' && props.selected) {
            stats(props.token, "GAE_INST", 'pt', Date.now() - 21600000).then(
                res => {
                    setData(res.data)
                }
            )
        }
    }, [props.token, props.selected])

    useEffect(() =>{
        console.log(data)
    }, [data])

    return (
        <div>
            <LineChart width={800} height={400} data={data} syncId="test">
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis type="number" dataKey="timestamp" height={40} domain={['dataMin', 'dataMax']}>
                    <Label value="pv" position="insideBottom" />
                </XAxis>
                <YAxis type="number" dataKey="idle" width={80}>
                    <Label value="Y" position="insideLeft" angle={90} />
                </YAxis>
                <Line
                    type="monotone"
                    dataKey="active"
                    stroke="#3e8e41"
                />
                <Line
                    type="monotone"
                    dataKey="idle"
                    stroke="#ff7300"
                />
                <Line
                    type="monotone"
                    dataKey="lameduck"
                    stroke="#0020b3"
                />f5e900
                <Line
                    type="monotone"
                    dataKey="loading"
                    stroke="#f5e900"
                />
            </LineChart>
        </div>
    );
}

export default connect(stateToProps)(Graphs);
