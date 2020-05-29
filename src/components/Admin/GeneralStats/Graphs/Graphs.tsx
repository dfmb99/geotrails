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

const data02 = [
    { name: 'Page A', uv: 300, pv: 2600, amt: 3400 },
    { name: 'Page B', uv: 400, pv: 4367, amt: 6400 },
    { name: 'Page C', uv: 300, pv: 1398, amt: 2400 },
    { name: 'Page D', uv: 200, pv: 9800, amt: 2400 },
    { name: 'Page E', uv: 278, pv: 3908, amt: 2400 },
    { name: 'Page F', uv: 189, pv: 4800, amt: 2400 },
    { name: 'Page G', uv: 189, pv: 4800, amt: 2400 },
];

const Graphs: FC<IProps> = (props: IProps) => {

    const [data, setData] = useState([])

    useEffect(() => {
        if (props.token !== '' && props.selected) {
            stats(props.token, "GAE_INST", 'pt', Date.now() - 86400000).then(
                res => {
                    console.log(res.data)
                    let data: any = []

                    for(let i = 0; i < res.data[0].points.length; i++) {
                        let object : any = {}
                        for(let j = 0; j < res.data.length; j++) {
                            object[res.data[j].tag] = res.data[j].points[i]
                        }
                        console.log(object)
                        break
                    }
                    console.log(data)
                }
            )
        }
    }, [props.token, props.selected])



    return (
        <div>
            <LineChart width={800} height={400} data={data02} syncId="test">
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis type="number" dataKey="pv" height={40}>
                    <Label value="pv" position="insideBottom" />
                </XAxis>
                <YAxis type="number" unit="%" width={80}>
                    <Label value="Y" position="insideLeft" angle={90} />
                </YAxis>
                <Line
                    type="monotone"
                    dataKey="uv"
                    stroke="#3e8e41"

                />
                <Line
                    type="monotone"
                    dataKey="pv"
                    stroke="#ff7300"

                />
            </LineChart>
        </div>
    );
}

export default connect(stateToProps)(Graphs);
